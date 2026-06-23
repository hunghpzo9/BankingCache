package com.banking.cache.config;

import com.banking.cache.config.properties.RedisClusterProperties;
import io.lettuce.core.cluster.ClusterClientOptions;
import io.lettuce.core.cluster.ClusterTopologyRefreshOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisClusterConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(RedisClusterProperties.class)
public class RedisClusterConfig {

    @Bean("clusterConnectionFactory")
    public RedisConnectionFactory clusterConnectionFactory(
            RedisClusterProperties props) {

        RedisClusterConfiguration config =
                new RedisClusterConfiguration(
                        props.getNodes());

        config.setPassword(
                RedisPassword.of(
                        props.getPassword()));

        ClusterTopologyRefreshOptions refreshOptions =
                ClusterTopologyRefreshOptions.builder()
                        .enableAllAdaptiveRefreshTriggers()
                        .enablePeriodicRefresh(
                                Duration.ofSeconds(30))
                        .build();

        ClusterClientOptions clientOptions =
                ClusterClientOptions.builder()
                        .topologyRefreshOptions(
                                refreshOptions)
                        .build();

        LettuceClientConfiguration lettuce =
                LettuceClientConfiguration.builder()
                        .commandTimeout(
                                props.getTimeout())
                        .clientOptions(
                                clientOptions)
                        .build();

        return new LettuceConnectionFactory(
                config,
                lettuce);
    }

    @Bean("clusterRedisTemplate")
    public RedisTemplate<String, Object> clusterRedisTemplate(
            @Qualifier("clusterConnectionFactory")
            RedisConnectionFactory factory) {

        RedisTemplate<String, Object> tpl = new RedisTemplate<>();
        tpl.setConnectionFactory(factory);

        var keySerializer = new StringRedisSerializer();
        var valueSerializer = new StringRedisSerializer();

        tpl.setKeySerializer(keySerializer);
        tpl.setHashKeySerializer(keySerializer);
        tpl.setValueSerializer(valueSerializer);
        tpl.setHashValueSerializer(valueSerializer);

        tpl.afterPropertiesSet();

        return tpl;
    }
}
