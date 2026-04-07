package com.ratelimiter;

/**
 * Request DTO representing an incoming API or service request.
 */
public class Request {
    private final String userId;
    private final long timestamp;

    public Request(String userId) {
        this.userId = userId;
        this.timestamp = System.currentTimeMillis();
    }

    public String getUserId() {
        return userId;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
