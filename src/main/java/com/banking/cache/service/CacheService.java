package com.banking.cache.service;

import com.banking.cache.constant.CicScript;
import com.banking.cache.model.AccountBalance;
import com.banking.cache.model.BusinessDecision;
import com.banking.cache.model.CacheEntry;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 3-tier access path theo luận văn (section 3.3):
 *
 *   L1 (Caffeine) → L2 (Redis) → DB (Core Banking)
 *
 * Thêm:
 *  - Request coalescing (single-flight) cho cùng key đang miss
 *  - Circuit Breaker bảo vệ Redis
 *  - Compute-in-Cache (CIC) qua Lua script
 *  - Audit log source (L1_HIT / REDIS_HIT / DB_HIT)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {
    @Qualifier("clusterRedisTemplate")
    private final RedisTemplate<String,Object> clusterRedisTemplate;

    @Qualifier("redisTemplate")
    private final RedisTemplate<String,Object> redisTemplate;
    private final RedisRoutingService  redisRoutingService;
    private final BenchmarkLogger benchmarkLogger;
    private final CoreBankingStub  coreBanking;
    private final L1CacheService l1CacheService;
    private final DistributedLockService         lockService;
    private final TtlRegistry                    ttlRegistry;

    private static final String KEY_PREFIX  = "balance:";
    private static final String LOCK_PREFIX = "lock:";
    private static final int   MAX_ATTEMPTS    = 20;
    private static final long  LOCK_TTL_MS = 10000;
    private static final long  BASE_BACKOFF_MS = 5;
    private static final Duration REDIS_TTL = Duration.ofSeconds(60);
    private static final double PER_BETA = 1.0; // tham số β điều chỉnh độ tích cực
    private static final AtomicInteger count =
            new AtomicInteger();
    private final ExecutorService refreshExecutor = Executors.newFixedThreadPool(
            Runtime.getRuntime().availableProcessors(),
            r -> {
                Thread t = new Thread(r, "cache-refresh-worker");
                t.setDaemon(true);  // không chặn JVM shutdown
                return t;
            }
    );

    @PreDestroy
    public void shutdownRefreshExecutor() {
        refreshExecutor.shutdown();
        try {
            if (!refreshExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                refreshExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            refreshExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // ── Request coalescing: map key → in-flight future ─────────────────────
    private final ConcurrentHashMap<String, CompletableFuture<AccountBalance>> inFlight
            = new ConcurrentHashMap<>();

    // ── Lua script: Compute-in-Cache (available = posted - pending) ─────────
    private static final RedisScript<List> CIC_SCRIPT = RedisScript.of("""
            local posted  = tonumber(redis.call('HGET', KEYS[1], 'posted'))
            local pending = tonumber(redis.call('HGET', KEYS[1], 'pending'))
            if posted == nil then return nil end
            local available = posted - (pending or 0)
            redis.call('HSET', KEYS[1], 'available', tostring(available))
            return {tostring(posted), tostring(pending), tostring(available),
                    redis.call('HGET', KEYS[1], 'version')}
            """, List.class);

    // ── Lua script: Version-guarded atomic update ───────────────────────────
    private static final RedisScript<Long> VERSION_GUARD_SCRIPT = RedisScript.of("""
            local current = tonumber(redis.call('HGET', KEYS[1], 'version') or '0')
            if current ~= tonumber(ARGV[1]) then return 0 end
            redis.call('HMSET', KEYS[1],
                'posted',    ARGV[2],
                'pending',   ARGV[3],
                'version',   tostring(current + 1),
                'updatedAt', ARGV[4])
            redis.call('EXPIRE', KEYS[1], ARGV[5])
            return 1
            """, Long.class);

    // ══════════════════════════════════════════════════════════════════════════
    //  PUBLIC API
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * 3-tier read: L1 → L2 → DB
     * L1 hit: ~0.5µs (Caffeine, in-process)
     * L2 hit: ~0.6ms (Redis)
     * DB hit: ~8ms   (Core Banking stub)
     */
    public CacheEntry<AccountBalance> getBalance(String accountId) throws InterruptedException {
        log.info("Count: {}", count.incrementAndGet());
        long start = System.nanoTime();
        String key = KEY_PREFIX + accountId;
        // ── Pha 1: Fast path (không khoá) ───────────────────────────────────
        CacheEntry<AccountBalance> fast = readCacheFastPath(key, accountId, start);
        if (fast != null) {
            return fast;
        }

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String lockToken = lockService.tryLockString(key, LOCK_TTL_MS);
            if (lockToken != null) {
                try {
                    // Double-check: có thể leader trước đã nạp xong trong lúc ta chờ giành lock
                    AccountBalance recheck = fetchFromRedis(key, accountId);
                    if (recheck != null) {
                        l1CacheService.putToL1(accountId, recheck);
                        long latencyUs =  (System.nanoTime() - start) / 1000;
                        benchmarkLogger.log(
                                "REDIS_HIT_DATA_NOT_NULL_RESULT",
                                accountId,
                                latencyUs);
                        return entry(key, recheck, "REDIS_HIT_DATA_NOT_NULL_RESULT", start);
                    }

                    // Ta là người thắng → query DB
                    AccountBalance db = coreBanking.fetchBalance(accountId);
                    populateBothTiers(accountId, key, db);
                    long latencyUs =  (System.nanoTime() - start) / 1000;
                    benchmarkLogger.log(
                            "DB_HIT_FALLBACK_RESULT_1",
                            accountId,
                            latencyUs);
                    return entry(key, db, "DB_HIT_FALLBACK_RESULT_1", start);

                } catch (Exception e) {
                    log.error("cache.db.error key={} attempt={}: {}", key, attempt, e.getMessage());
                    throw e;
                } finally {
                    lockService.unlock(key);
                }
            }

            // Không giành được lock → backoff mũ + jitter, rồi thử lại
            // sleep = base * 2^(attempt-1) + U(0, base/2 * 2^(attempt-1))
            long sleepMs = backoffMs(attempt);
            Thread.sleep(sleepMs);

            // Sau khi ngủ, thử đọc lại cache trước khi giành lock lần nữa
            AccountBalance afterWait = fetchFromRedis(key, accountId);
            if (afterWait != null) {
                l1CacheService.putToL1(accountId, afterWait);
                long latencyUs =  (System.nanoTime() - start) / 1000;
                benchmarkLogger.log(
                        "REDIS_HIT_DATA_NOT_NULL_RESULT",
                        accountId,
                        latencyUs);
                return entry(key, afterWait, "REDIS_HIT_DATA_NOT_NULL_RESULT", start);
            }
        }

        // ── Pha 3: Fallback - hết lượt thử lock ─────────────────────────────
        log.warn("cache.lock.exhausted key={} maxAttempts={}", key, MAX_ATTEMPTS);

        AccountBalance recheck = fetchFromRedis(key, accountId);
        if (recheck != null) {
            l1CacheService.putToL1(accountId, recheck);
            long latencyUs =  (System.nanoTime() - start) / 1000;
            benchmarkLogger.log(
                    "REDIS_HIT_DATA_NOT_NULL_RESULT",
                    accountId,
                    latencyUs);
            return entry(key, recheck, "REDIS_HIT_DATA_NOT_NULL_RESULT", start);
        }

        AccountBalance fallback = coreBanking.fetchBalance(accountId);
        long latencyUs =  (System.nanoTime() - start) / 1000;
        benchmarkLogger.log(
                "DB_HIT_FALLBACK_RESULT_2",
                accountId,
                latencyUs);
        maybeTriggerEarlyRecompute(key, accountId);
        populateBothTiers(accountId, key, fallback);
        return entry(key, fallback, "DB_HIT_FALLBACK_RESULT_2", start);
    }

    /** sleep = base * 2^(attempt-1) + U(0, base/2 * 2^(attempt-1)) */
    private long backoffMs(int attempt) {
        long exp = BASE_BACKOFF_MS * (1L << (attempt - 1));
        long jitter = ThreadLocalRandom.current().nextLong(0, (BASE_BACKOFF_MS / 2) * (1L << (attempt - 1)) + 1);
        return exp + jitter;
    }

    @CircuitBreaker(name = "redis-cb", fallbackMethod = "fastPathFallback")
    private CacheEntry<AccountBalance> readCacheFastPath(String key, String accountId, long start) {
        // L1 trước (rẻ nhất)
        AccountBalance l1 = l1CacheService.getFromL1(accountId);
        if (l1 != null) {
            long latencyUs =  (System.nanoTime() - start) / 1000;
            benchmarkLogger.log(
                    "L1_HIT_RESULT",
                    accountId,
                    latencyUs);
            return entry(key, l1, "L1_HIT_RESULT", start);
        }

        // L2 sau
        AccountBalance l2 = fetchFromRedis(key, accountId);
        maybeTriggerEarlyRecompute(key, accountId);
        if (l2 != null) {
            l1CacheService.putToL1(accountId, l2);
            maybeTriggerEarlyRecompute(key, accountId);
            long latencyUs = (System.nanoTime() - start) / 1000;
            benchmarkLogger.log(
                    "REDIS_HIT_DATA_NOT_NULL_RESULT",
                    accountId,
                    latencyUs);
            return entry(key, l2, "REDIS_HIT_DATA_NOT_NULL_RESULT", start);
        }

        return null; // miss thật sự → Pha 2
    }

    /**
     * PER: score = t_now - (TTL_remaining * beta * ln(U))
     * U ~ Uniform(0,1). Khi score >= t_expires → kích hoạt làm mới nền.
     *
     * Cách triển khai tương đương dễ hiểu hơn: xác suất refresh tăng dần khi
     * càng gần hết hạn, và tăng nhanh hơn nếu lần fetch DB trước đó chậm.
     */
    private void maybeTriggerEarlyRecompute(String key, String accountId) {
        Long ttlSeconds = redisTemplate.getExpire(key);
        if (ttlSeconds == null || ttlSeconds < 0) return; // không có TTL hoặc key không tồn tại

        int totalTtl = ttlRegistry.getTtl(key);
        if (totalTtl <= 0) return;

        double ttlRemaining = ttlSeconds; // giây còn lại
        double u = ThreadLocalRandom.current().nextDouble(0.0001, 1.0); // tránh ln(0)

        // score càng âm (sâu) khi ttlRemaining càng nhỏ và beta càng lớn
        double delta = ttlRemaining * PER_BETA * Math.log(u); // ln(U) < 0
        double score = System.currentTimeMillis() / 1000.0 - delta;
        double expiresAtEpochSec = System.currentTimeMillis() / 1000.0 + ttlRemaining;

        if (score >= expiresAtEpochSec) {
            log.debug("PER triggered for key={} ttlRemaining={}s", key, ttlRemaining);
            asyncRefresh(key, accountId);
        }
    }

    /** Làm mới cache nền, không block fast path. */
    private void asyncRefresh(String key, String accountId) {
        CompletableFuture.runAsync(() -> {
            try {
                AccountBalance fresh = coreBanking.fetchBalance(accountId);
                populateBothTiers(accountId, key, fresh);
                log.debug("asyncRefresh completed for key={}", key);
            } catch (Exception e) {
                log.warn("asyncRefresh failed for key={}: {}", key, e.getMessage());
            }
        }, refreshExecutor);
    }

    /**
     * Compute-in-Cache: tính available balance trong Redis (1 round-trip).
     * Thay vì 2 call riêng (posted + pending) → tính ở service.
     */
    public BusinessDecision computeInCache(
            String accountId,
            String amount
    ) throws JsonProcessingException, InterruptedException {


        String key = KEY_PREFIX + accountId;

        getBalance(accountId);

        RedisTemplate<String,Object> redis =
                redisRoutingService.current();


        String json = redis.execute(
                CicScript.BUSINESS_CHECK_SCRIPT,
                RedisSerializer.string(),   // key serializer
                RedisSerializer.string(),   // value/return serializer — ép về String, bỏ qua @class
                List.of(key),
                amount
        );


        if(json == null){


            AccountBalance fresh =
                    coreBanking.fetchBalance(accountId);


            populateBothTiers(
                    accountId,
                    key,
                    fresh
            );


            BigDecimal txn =
                    new BigDecimal(amount);



            if(fresh.getAvailable()
                    .compareTo(txn)>=0){


                return BusinessDecision.allow(
                        fresh.getAvailable()
                                .subtract(txn)
                );
            }


            return BusinessDecision.reject(
                    "INSUFFICIENT_BALANCE"
            );
        }



        ObjectMapper mapper =
                new ObjectMapper();


        JsonNode node =
                mapper.readTree(json);



        String decision =
                node.get("decision")
                        .asText();



        if("ALLOW".equals(decision)){


            return BusinessDecision.allow(
                    new BigDecimal(
                            node.get("remainingBalance")
                                    .asText()
                    )
            );
        }



        return BusinessDecision.reject(
                node.get("reason")
                        .asText()
        );
    }

    /**
     * Version-guarded write: chỉ ghi nếu version khớp (tránh lost update).
     * Trả về true nếu ghi thành công, false nếu version conflict.
     */
    @CircuitBreaker(name = "redis-cb", fallbackMethod = "writeFallback")
    public boolean updateBalance(String accountId, AccountBalance newBalance) {
        String key = KEY_PREFIX + accountId;

        Long updated = clusterRedisTemplate.execute(VERSION_GUARD_SCRIPT,
                List.of(key),
                String.valueOf(newBalance.getVersion()),
                newBalance.getPosted().toPlainString(),
                newBalance.getPending().toPlainString(),
                Instant.now().toString(),
                String.valueOf((int) REDIS_TTL.toSeconds()));

        if (updated == null || updated == 0L) {
            log.warn("Version conflict for key={} expectedVersion={}", key, newBalance.getVersion());
            return false;
        }

        l1CacheService.evictL1(accountId);
        return true;
    }

    /**
     * Xoá cache (cả L1 + L2) khi DB có thay đổi (CDC event).
     */
    @CacheEvict(value = "balances", key = "#accountId")
    public void invalidate(String accountId) {
        String key = KEY_PREFIX + accountId;
        clusterRedisTemplate.delete(key);
        log.info("Cache invalidated for accountId={}", accountId);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Request coalescing: nhiều request cùng miss một key
     * → chỉ 1 call Redis thật sự, các request còn lại chờ future.
     */
    @CircuitBreaker(name = "redis-cb", fallbackMethod = "redisFallback")
    private AccountBalance getFromRedisCoalesced(String key, String accountId, long start) {
        // Nếu đang có in-flight request cho key này → chờ thay vì gọi thêm
        CompletableFuture<AccountBalance> existing = inFlight.get(key);
        if (existing != null) {
            try {
                log.debug("Coalesced request for key={}", key);
                return existing.join();   // chờ leader
            } catch (Exception e) {
                return null;
            }
        }

        CompletableFuture<AccountBalance> future = new CompletableFuture<>();
        inFlight.put(key, future);
        try {
            AccountBalance result = fetchFromRedis(key, accountId);
            future.complete(result);
            return result;
        } catch (Exception e) {
            future.completeExceptionally(e);
            return null;
        } finally {
            inFlight.remove(key);
        }
    }

    @SuppressWarnings("unchecked")
    private AccountBalance fetchFromRedis(String key, String accountId) {
        RedisTemplate<String,Object> redis =
                redisRoutingService.current();

        long start = System.nanoTime();
        Map<Object, Object> hash = redis.opsForHash().entries(key);
        long latencyUs = (System.nanoTime() - start) / 1000;
        benchmarkLogger.log(
                "REDIS_HIT_QUERY",
                accountId,
                latencyUs);

        if (hash.isEmpty()) return null;

        return AccountBalance.builder()
                .accountId(accountId)
                .posted(new BigDecimal(hash.getOrDefault("posted",  "0").toString()))
                .pending(new BigDecimal(hash.getOrDefault("pending", "0").toString()))
                .available(new BigDecimal(hash.getOrDefault("available", "0").toString()))
                .version(Long.parseLong(hash.getOrDefault("version", "0").toString()))
                .build();
    }

    private void populateRedisOnly(String key, AccountBalance balance) {
        // Lưu vào Redis dưới dạng Hash (thuận tiện cho CIC Lua script)
        RedisTemplate<String,Object> redis =
                redisRoutingService.current();

        redis.opsForHash().putAll(key, Map.of(
                "posted",     balance.getPosted().toPlainString(),
                "pending",    balance.getPending().toPlainString(),
                "available",  balance.getAvailable().toPlainString(),
                "version",    String.valueOf(balance.getVersion()),
                "updatedAt",  Instant.now().toString(),
                "dailySpent", balance.getDailySpent().toPlainString(),
                "dailyLimit", balance.getDailyLimit().toPlainString(),
                "txnLimit",   balance.getTxnLimit().toPlainString(),
                "status",     balance.getStatus()
        ));
        redis.expire(key, REDIS_TTL);
    }

    private void populateBothTiers(String accountId, String key, AccountBalance balance) {
        l1CacheService.putToL1(accountId, balance);

        RedisTemplate<String,Object> redis = redisRoutingService.current();
        redis.opsForHash().putAll(key, Map.of(
                "posted",     balance.getPosted().toPlainString(),
                "pending",    balance.getPending().toPlainString(),
                "available",  balance.getAvailable().toPlainString(),
                "version",    String.valueOf(balance.getVersion()),
                "updatedAt",  Instant.now().toString(),
                "dailySpent", balance.getDailySpent().toPlainString(),
                "dailyLimit", balance.getDailyLimit().toPlainString(),
                "txnLimit",   balance.getTxnLimit().toPlainString(),
                "status",     balance.getStatus()
        ));
        redis.expire(key, Duration.ofSeconds(ttlRegistry.getTtl(key)));
    }


    private CacheEntry<AccountBalance> entry(String key, AccountBalance val,
                                              String source, long start) {
        return CacheEntry.<AccountBalance>builder()
                .key(key).value(val).source(source)
                .consistencyTier("BOUNDED_STALE")
                .fetchedAt(Instant.now())
                .latencyMs(System.currentTimeMillis() - start)
                .build();
    }

    // ── Fallback methods ─────────────────────────────────────────────────────

    private AccountBalance redisFallback(String key, String accountId, Throwable t) {
        log.warn("Redis CB open – falling through to DB for key={}: {}", key, t.getMessage());
        return null;   // caller sẽ xuống DB tier
    }

    private AccountBalance cicFallback(String accountId, Throwable t) {
        log.warn("CIC fallback – fetching from DB for accountId={}: {}", accountId, t.getMessage());
        return coreBanking.fetchBalance(accountId);
    }

    private boolean writeFallback(String accountId, AccountBalance b, Throwable t) {
        log.error("Redis write failed for accountId={}: {}", accountId, t.getMessage());
        return false;
    }
}
