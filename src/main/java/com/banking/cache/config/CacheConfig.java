package com.banking.cache.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Duration;

/**
 * Cấu hình 2 tầng cache:
 *  L1 - Caffeine (in-process, W-TinyLFU, ~0.5µs)
 *  L2 - Redis    (distributed, ~0.6ms)
 */
@Configuration
public class CacheConfig {

    // ── L1: Caffeine ──────────────────────────────────────────────────────────

    /**
     * CacheManager mặc định dùng Caffeine (L1).
     * Spring @Cacheable sẽ hit L1 trước.
     */
    @Bean
    @Primary
    public CacheManager caffeineCacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();
        manager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(5000)
                .expireAfterWrite(Duration.ofSeconds(30))
                .recordStats());                     // bật stats cho Micrometer
        manager.setAsyncCacheMode(true);             // non-blocking với virtual threads
        return manager;
    }

}
