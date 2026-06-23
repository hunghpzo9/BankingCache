package com.banking.cache.service;

import com.banking.cache.config.RedisClusterHealthIndicator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisRoutingService {

    private final RedisClusterHealthIndicator health;
    private final RedisTemplate<String,Object> cluster;
    private final RedisTemplate<String,Object> fallback;

    public RedisRoutingService(
            RedisClusterHealthIndicator health,

            @Qualifier("clusterRedisTemplate")
            RedisTemplate<String,Object> cluster,

            @Qualifier("redisTemplate")
            RedisTemplate<String,Object> fallback) {

        this.health = health;
        this.cluster = cluster;
        this.fallback = fallback;
    }

    public RedisTemplate<String,Object> current() {
        return health.isClusterAlive()
                ? cluster
                : fallback;
    }
}