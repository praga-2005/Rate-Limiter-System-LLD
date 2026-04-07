package com.ratelimiter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fixed Window Strategy
 * This strategy divides time into fixed-size windows and allows a maximum
 * number of requests in each window. It is simpler than Sliding Window but can
 * lead to a burst of requests at window boundaries (e.g., end of one minute and start of the next).
 */
public class FixedWindowStrategy implements IRateLimitingStrategy {
    private final int limit;
    private final long windowMillis;
    private final ConcurrentHashMap<String, FixedWindowBucket> userBuckets = new ConcurrentHashMap<>();

    public FixedWindowStrategy(int limit, int windowSeconds) {
        this.limit = limit;
        this.windowMillis = windowSeconds * 1000L;
    }

    private static class FixedWindowBucket {
        final AtomicInteger count = new AtomicInteger(0);
        volatile long windowStart;

        FixedWindowBucket(long windowStart) {
            this.windowStart = windowStart;
        }
    }

    @Override
    public boolean isAllowed(String userId) {
        long currentTime = System.currentTimeMillis();
        FixedWindowBucket bucket = userBuckets.computeIfAbsent(userId, k -> new FixedWindowBucket(currentTime));

        synchronized (bucket) {
            // Check if we are still in the same window
            if (currentTime - bucket.windowStart >= windowMillis) {
                // New window, reset count and start time
                bucket.windowStart = currentTime;
                bucket.count.set(0);
            }

            // Check limit
            if (bucket.count.get() < limit) {
                bucket.count.incrementAndGet();
                return true;
            }
            return false;
        }
    }
}
