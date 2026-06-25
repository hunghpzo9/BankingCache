package com.banking.cache.config;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
@Log4j2
public class RedisClusterHealthIndicator implements HealthIndicator {

    private final RedisConnectionFactory clusterConnectionFactory;

    public RedisClusterHealthIndicator(
            @Qualifier("clusterConnectionFactory")
            RedisConnectionFactory clusterConnectionFactory) {

        this.clusterConnectionFactory =
                clusterConnectionFactory;
    }

    private volatile boolean currentState = true;

    public boolean isClusterAlive() {
        return currentState;
    }

    @PostConstruct
    public void init() {
        log.info("RedisClusterHealthIndicator CREATED");
    }

    @Scheduled(fixedDelay = 1000)
    public void checkCluster() {

        boolean newState;

        try {

            String pong =
                    clusterConnectionFactory
                            .getConnection()
                            .ping();

            newState = "PONG".equalsIgnoreCase(pong);

        } catch (Exception ex) {

            newState = false;
        }

        if (newState != currentState) {
            if (newState) {
                log.warn(
                        "Redis Cluster RECOVERED. Switching back to cluster mode.");
            } else {
                log.error(
                        "Redis Cluster DOWN. Switching to standalone Redis.");
            }
            currentState = newState;
        }
    }

    @Override
    public Health health() {

        try {

            String pong = clusterConnectionFactory
                    .getConnection()
                    .ping();

            log.debug("Redis Cluster health check OK: {}", pong);

            return Health.up()
                    .withDetail("cluster", "UP")
                    .withDetail("ping", pong)
                    .build();

        } catch (Exception ex) {

            log.error(
                    "Redis Cluster health check FAILED. Fallback will be used.",
                    ex);

            return Health.down(ex)
                    .withDetail("cluster", "DOWN")
                    .build();
        }
    }
}