package com.banking.cache;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Banking Cache Sidecar - Lightweight Spring Boot 3 app
 *
 * Startup optimizations:
 *  - Undertow thay Tomcat (nhẹ hơn ~30%)
 *  - Virtual threads (Project Loom, Java 21)
 *  - Lazy bean initialization
 *  - Minimal dependencies
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
public class BankingCacheApplication {

    public static void main(String[] args) {
        // Tắt banner để khởi nhanh hơn 1 chút
        var app = new SpringApplication(BankingCacheApplication.class);
        app.run(args);
    }
}
