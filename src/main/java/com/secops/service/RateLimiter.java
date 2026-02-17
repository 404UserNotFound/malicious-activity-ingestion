package com.secops.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Simple rate limiter using a fixed delay between requests.
 * Used a conservative approach with Thread.sleep to ensure compliance with API rate limits.
 * For production, would use Resilience4j RateLimiter for better control.
 */
@Slf4j
@Service
public class RateLimiter {
    private final long delayMs;

    public RateLimiter(
            @Value("${analytics.rate.limit.permits}") int permits,
            @Value("${analytics.rate.limit.period}") int periodSeconds) {
        this.delayMs = (periodSeconds * 1000L) / permits;
        log.info("Rate limiter initialised: {} requests per {}s = {}ms delay between requests",
                permits, periodSeconds, delayMs);
    }

    public synchronized void acquire() throws InterruptedException {
        Thread.sleep(delayMs);
    }
}

