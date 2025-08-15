package com.inventory.common.infrastructure.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configuration for rate limiting using Bucket4j.
 * Provides rate limiting buckets for different API endpoints.
 */
@Configuration
public class RateLimitConfig {

    @Value("${app.rate-limit.requests-per-minute:100}")
    private int requestsPerMinute;

    @Value("${app.rate-limit.burst-size:20}")
    private int burstSize;

    /**
     * Create a rate limiting bucket for general API endpoints.
     */
    @Bean
    public Bucket generalApiBucket() {
        Bandwidth limit = Bandwidth.classic(requestsPerMinute, Refill.greedy(requestsPerMinute, Duration.ofMinutes(1)));
        Bandwidth burst = Bandwidth.classic(burstSize, Refill.greedy(burstSize, Duration.ofMinutes(1)));
        
        return Bucket.builder()
                .addLimit(limit)
                .addLimit(burst)
                .build();
    }

    /**
     * Create a rate limiting bucket for authentication endpoints.
     */
    @Bean
    public Bucket authApiBucket() {
        // More restrictive for auth endpoints
        Bandwidth limit = Bandwidth.classic(10, Refill.greedy(10, Duration.ofMinutes(1)));
        Bandwidth burst = Bandwidth.classic(5, Refill.greedy(5, Duration.ofMinutes(1)));
        
        return Bucket.builder()
                .addLimit(limit)
                .addLimit(burst)
                .build();
    }

    /**
     * Create a rate limiting bucket for reporting endpoints.
     */
    @Bean
    public Bucket reportingApiBucket() {
        // Less restrictive for reporting endpoints
        Bandwidth limit = Bandwidth.classic(30, Refill.greedy(30, Duration.ofMinutes(1)));
        Bandwidth burst = Bandwidth.classic(10, Refill.greedy(10, Duration.ofMinutes(1)));
        
        return Bucket.builder()
                .addLimit(limit)
                .addLimit(burst)
                .build();
    }
}
