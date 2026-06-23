package com.banking.cache.service;

import com.banking.cache.model.AccountBalance;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Giả lập Core Banking DB.
 *
 * Trong thực tế → thay bằng JPA/JDBC gọi Postgres / Oracle.
 * Stub này:
 *  - Thêm latency 8ms ± 4ms (xấp xỉ số trong luận văn)
 *  - Đếm tổng số query để đo "DB hit reduction" ở Chapter 4
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CoreBankingStub {

    /** Đếm số lần DB thực sự được gọi (cho metrics / experiment) */
    public final AtomicLong dbQueryCount = new AtomicLong(0);
    private final BenchmarkLogger benchmarkLogger;

    /** In-memory "database" */
    private final ConcurrentHashMap<String, AccountBalance> store = new ConcurrentHashMap<>();

    public AccountBalance fetchBalance(String accountId) {
        long count = dbQueryCount.incrementAndGet();
        simulateDbLatency();
        log.debug("DB query #{} for accountId={}", count, accountId);

        return store.computeIfAbsent(accountId, id -> AccountBalance.builder()
                .accountId(id)
                .posted(new BigDecimal("10000.00"))
                .pending(new BigDecimal("500.00"))
                .available(new BigDecimal("9500.00"))
                .dailySpent(new BigDecimal("1200.00"))
                .dailyLimit(new BigDecimal("5000.00"))
                .txnLimit(new BigDecimal("2000.00"))
                .status("ACTIVE")
                .version(1L)
                .updatedAt(Instant.now())
                .build());
    }

    public void updateBalance(String accountId, BigDecimal posted, BigDecimal pending) {
        store.compute(accountId, (id, existing) -> {
            long ver = existing != null ? existing.getVersion() + 1 : 1L;
            return AccountBalance.builder()
                    .accountId(id)
                    .posted(posted)
                    .pending(pending)
                    .available(posted.subtract(pending))
                    .version(ver)
                    .updatedAt(Instant.now())
                    .build();
        });
    }

    public long getDbQueryCount() { return dbQueryCount.get(); }
    public void  resetQueryCount() { dbQueryCount.set(0); }

    private void simulateDbLatency() {
        try {
            // 8ms base + random ±4ms (giống luận văn)
            long latency = 6 + (long)(Math.random() * 8);
            Thread.sleep(latency);
            benchmarkLogger.log(
                    "DB_HIT_QUERY",
                    "",
                    latency);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
