package com.banking.cache.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

/**
 * Distributed Lock qua Redis (SETNX + TTL), dùng cho Double-Checked Locking
 * (Hình 2.3 trong luận văn).
 *
 * Khác với ConcurrentHashMap (chỉ coalesce trong 1 JVM), lock này hoạt động
 * đúng giữa NHIỀU instance/pod, vì tất cả đều check cùng 1 key trên Redis.
 *
 *   tryLock(key)  → SET lock:{key} {token} NX PX {timeoutMs}
 *   unlock(key)   → chỉ xoá nếu token khớp (tránh xoá nhầm lock của thread khác
 *                    trong trường hợp lock đã hết hạn và bị thread khác chiếm)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DistributedLockService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String LOCK_PREFIX = "lock:";

    // ThreadLocal lưu token để unlock đúng lock mình đã giành
    private final ThreadLocal<String> lockToken = new ThreadLocal<>();

    /** Unlock an toàn: chỉ DEL nếu giá trị (token) khớp - tránh giải phóng nhầm lock của người khác */
    private static final RedisScript<Long> UNLOCK_SCRIPT = RedisScript.of("""
            if redis.call('GET', KEYS[1]) == ARGV[1] then
                return redis.call('DEL', KEYS[1])
            else
                return 0
            end
            """, Long.class);

    /**
     * Cố gắng giành lock cho key trong tối đa timeoutMs.
     * Trả về true nếu giành được, false nếu hết thời gian.
     */
    public boolean tryLock(String key, long timeoutMs) {
        String lockKey = LOCK_PREFIX + key;
        String token   = UUID.randomUUID().toString();

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, token, Duration.ofMillis(timeoutMs));

        if (Boolean.TRUE.equals(acquired)) {
            lockToken.set(token);
            return true;
        }
        return false;
    }
    public String tryLockString(String key, long timeoutMs) {
        String lockKey = LOCK_PREFIX + key;
        String token   = UUID.randomUUID().toString();

        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, token, Duration.ofMillis(timeoutMs));

        if (Boolean.TRUE.equals(acquired)) {
            lockToken.set(token);
            return token;
        }
        return null;
    }

    /** Giải phóng lock đã giành bởi tryLock(). An toàn khi gọi nhiều lần / không giữ lock. */
    public void unlock(String key) {
        String token = lockToken.get();
        if (token == null) return;

        try {
            redisTemplate.execute(UNLOCK_SCRIPT,
                    List.of(LOCK_PREFIX + key), token);
        } finally {
            lockToken.remove();
        }
    }
}