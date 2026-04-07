package com.ratelimiter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Main Class to simulate the Rate Limiter System with multiple users.
 * This demonstrates the Strategy Design Pattern and thread-safety.
 */
public class Main {
    public static void main(String[] args) throws InterruptedException {
        int limit = 5;
        int windowSeconds = 10;

        System.out.println("========== SLIDING WINDOW STRATEGY (Primary) ==========");
        RateLimiter slidingWindowLimiter = new RateLimiter(new SlidingWindowStrategy(limit, windowSeconds));
        simulateRequests(slidingWindowLimiter, "user1", 7);
        simulateRequests(slidingWindowLimiter, "user2", 3);

        Thread.sleep(11000); // Wait for window to expire
        System.out.println("\n--- After 11 Seconds (New Window) ---");
        simulateRequests(slidingWindowLimiter, "user1", 2);

        System.out.println("\n========== TOKEN BUCKET STRATEGY ==========");
        RateLimiter tokenBucketLimiter = new RateLimiter(new TokenBucketStrategy(limit, windowSeconds));
        simulateRequests(tokenBucketLimiter, "user3", 8);

        System.out.println("\n========== FIXED WINDOW STRATEGY ==========");
        RateLimiter fixedWindowLimiter = new RateLimiter(new FixedWindowStrategy(limit, windowSeconds));
        simulateRequests(fixedWindowLimiter, "user4", 6);
        
        System.out.println("\n========== CONCURRENT REQUESTS TEST (user5) ==========");
        simulateConcurrentRequests(slidingWindowLimiter, "user5", 10);
    }

    private static void simulateRequests(RateLimiter limiter, String userId, int count) {
        System.out.println("User: " + userId + " sending " + count + " requests...");
        for (int i = 1; i <= count; i++) {
            boolean allowed = limiter.handleRequest(new Request(userId));
            System.out.println("  Request " + i + ": " + (allowed ? "ALLOWED" : "BLOCKED"));
        }
    }

    private static void simulateConcurrentRequests(RateLimiter limiter, String userId, int count) throws InterruptedException {
        System.out.println("User: " + userId + " sending " + count + " concurrent requests...");
        ExecutorService executor = Executors.newFixedThreadPool(5);
        for (int i = 1; i <= count; i++) {
            executor.submit(() -> {
                boolean allowed = limiter.handleRequest(new Request(userId));
                System.out.println("  Thread: " + Thread.currentThread().getName() + " -> " + (allowed ? "ALLOWED" : "BLOCKED"));
            });
        }
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
    }
}
