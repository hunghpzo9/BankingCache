package com.banking.cache.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * TtlRegistry: tra cứu TTL (giây) theo từng key/loại key.
 *
 * Đơn giản hoá cho demo: mọi key dùng TTL mặc định.
 * Production có thể mở rộng để TTL khác nhau theo loại dữ liệu
 * (balance, profile, limits...) hoặc theo consistency tier.
 */
@Component
public class TtlRegistry {

    private static final int DEFAULT_TTL_SECONDS = 600;

    private final ConcurrentHashMap<String, Integer> overrides = new ConcurrentHashMap<>();

    public int getTtl(String key) {
        return overrides.getOrDefault(prefix(key), DEFAULT_TTL_SECONDS);
    }

    /** Cho phép cấu hình TTL riêng theo prefix, vd "balance:" -> 30s */
    public void setTtl(String keyPrefix, int seconds) {
        overrides.put(keyPrefix, seconds);
    }

    private String prefix(String key) {
        int idx = key.indexOf(':');
        return idx > 0 ? key.substring(0, idx + 1) : key;
    }
}