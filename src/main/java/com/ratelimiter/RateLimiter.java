package com.ratelimiter;

/**
 * Main Controller for Rate Limiter System.
 * Uses Strategy Design Pattern to separate the core logic from the implementation.
 */
public class RateLimiter {
    private final IRateLimitingStrategy strategy;

    public RateLimiter(IRateLimitingStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * @param request Data transfer object for incoming requests.
     * @return true if the request is permitted by the current strategy.
     */
    public boolean handleRequest(Request request) {
        return strategy.isAllowed(request.getUserId());
    }
}
