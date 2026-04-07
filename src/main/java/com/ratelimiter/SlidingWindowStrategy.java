package com.ratelimiter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Deque;
import java.util.LinkedList;

/**
 * Sliding Window Algorithm (Primary Approach)
 * It maintains a queue of timestamps for each user within the window.
 * This is more accurate than Fixed Window as it avoids the "burst at the edges" problem.
 */
public class SlidingWindowStrategy implements IRateLimitingStrategy {
    private final int limit;
    private final long windowMillis;
    private final ConcurrentHashMap<String, Deque<Long>> userRequests = new ConcurrentHashMap<>();

    public SlidingWindowStrategy(int limit, int windowSeconds) {
        this.limit = limit;
        this.windowMillis = windowSeconds * 1000L;
    }

    @Override
    public boolean isAllowed(String userId) {
        long currentTime = System.currentTimeMillis();
        
        // Compute the window for this user thread-safely
        // ComputeIfAbsent is used to ensure atomic creation of the queue for local use
        Deque<Long> timestamps = userRequests.computeIfAbsent(userId, k -> new LinkedList<>());

        synchronized (timestamps) {
            // Remove timestamps that are outside the current window
            while (!timestamps.isEmpty() && (currentTime - timestamps.peek()) > windowMillis) {
                timestamps.poll();
            }

            // Check if the current request is within the limit
            if (timestamps.size() < limit) {
                timestamps.add(currentTime);
                return true;
            }
            return false;
        }
    }
}
