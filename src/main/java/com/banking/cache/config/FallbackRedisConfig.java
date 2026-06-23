package com.banking.cache.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class FallbackRedisConfig {

    @Bean("fallbackConnectionFactory")
    public RedisConnectionFactory fallbackConnectionFactory(
            RedisProperties props) {

        RedisStandaloneConfiguration config =
                new RedisStandaloneConfiguration();

        config.setHostName(props.getHost());
        config.setPort(props.getPort());

        return new LettuceConnectionFactory(config);
    }

    // ── L2: Redis ─────────────────────────────────────────────────────────────

    /**
     * RedisTemplate dùng String key + JSON value.
     * Serializer JSON giúp đọc được bằng redis-cli.
     */
    @Bean(name = "redisTemplate")
    public RedisTemplate<String,Object> redisTemplate(
            @Qualifier("fallbackConnectionFactory")
            RedisConnectionFactory factory) {
        RedisTemplate<String, Object> tpl = new RedisTemplate<>();
        tpl.setConnectionFactory(factory);

        var keySerializer   = new StringRedisSerializer();
        var valueSerializer = new StringRedisSerializer();

        tpl.setKeySerializer(keySerializer);
        tpl.setHashKeySerializer(keySerializer);
        tpl.setValueSerializer(valueSerializer);
        tpl.setHashValueSerializer(valueSerializer);
        tpl.afterPropertiesSet();
        return tpl;
    }
}
