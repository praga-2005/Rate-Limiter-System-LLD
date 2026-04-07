package com.ratelimiter;

/**
 * Interface for all Rate Limiting Strategies.
 * Follows the Strategy Design Pattern for modularity and flexibility.
 */
public interface IRateLimitingStrategy {
    /**
     * @param userId Unique identifier for the user.
     * @return true if the request is allowed, false otherwise.
     */
    boolean isAllowed(String userId);
}
