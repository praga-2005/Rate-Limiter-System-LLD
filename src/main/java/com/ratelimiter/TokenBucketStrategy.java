package com.ratelimiter;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Token Bucket Strategy
 * Refills tokens linearly based on elapsed time within the window.
 * Allows for burst traffic but limits overall throughput to a fixed rate.
 */
public class TokenBucketStrategy implements IRateLimitingStrategy {
    private final int capacity;
    private final double refillRatePerMillis;
    private final ConcurrentHashMap<String, TokenBucket> userBuckets = new ConcurrentHashMap<>();

    public TokenBucketStrategy(int capacity, int windowSeconds) {
        this.capacity = capacity;
        // Refill Rate = (Capacity / windowSeconds) tokens per second
        this.refillRatePerMillis = (double) capacity / (windowSeconds * 1000.0);
    }

    private static class TokenBucket {
        double tokens;
        long lastRefillTime;

        TokenBucket(double capacity, long now) {
            this.tokens = capacity;
            this.lastRefillTime = now;
        }
    }

    @Override
    public boolean isAllowed(String userId) {
        long currentTime = System.currentTimeMillis();
        TokenBucket bucket = userBuckets.computeIfAbsent(userId, k -> new TokenBucket(capacity, currentTime));

        synchronized (bucket) {
            refill(bucket, currentTime);

            if (bucket.tokens >= 1.0) {
                bucket.tokens -= 1.0;
                return true;
            }
            return false;
        }
    }

    private void refill(TokenBucket bucket, long now) {
        long timePassed = now - bucket.lastRefillTime;
        double tokensToAdd = timePassed * refillRatePerMillis;
        bucket.tokens = Math.min(capacity, bucket.tokens + tokensToAdd);
        bucket.lastRefillTime = now;
    }
}
