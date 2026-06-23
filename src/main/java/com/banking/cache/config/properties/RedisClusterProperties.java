package com.banking.cache.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

@Data
@ConfigurationProperties(prefix = "app.redis.cluster")
public class RedisClusterProperties {

    private List<String> nodes;
    private String password;
    private Duration timeout;
}