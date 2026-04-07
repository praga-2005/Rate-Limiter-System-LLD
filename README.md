# Rate Limiter System - Java Implementation

## Overview
A robust, thread-safe, and scalable Rate Limiter System built using Java. This implementation demonstrates modern Low-Level Design (LLD) principles, specifically focusing on the **Strategy Design Pattern** and **Thread Safety**.

## Features
- **Sliding Window Algorithm (Primary)**: Accurate request windowing using dequeues.
- **Fixed Window Algorithm**: Simple and efficient windowing.
- **Token Bucket Algorithm**: Supports bursty traffic with linear refill logic.
- **Thread Safety**: Uses `ConcurrentHashMap` and `synchronized` blocks to handle concurrent requests.
- **Scalable Design**: Easily add new algorithms by implementing the `IRateLimitingStrategy` interface.

## System Components (LLD)

### 1. Class Diagram (Text Representation)
- `RateLimiter` (Context) → Aggregates `IRateLimitingStrategy` (Interface)
- `IRateLimitingStrategy` ← Implemented by:
  - `SlidingWindowStrategy`
  - `FixedWindowStrategy`
  - `TokenBucketStrategy`
- `Request` (DTO)
- `UserBucket / ClientBucket` (State containers specific to each strategy)

### 2. Classes & Responsibilities
- **RateLimiter**: Acts as the main API and entry point.
- **IRateLimitingStrategy**: Defines the contract for all rate-limiting algorithms.
- **Request**: Encapsulates request data like `userId`.
- **Strategies**: Implement the core logic of each algorithm and manage user-specific counters or buckets.

## Design Patterns Used
1. **Strategy Pattern**: Used to switch between sliding window, token bucket, and fixed window at runtime.
2. **Factory Pattern (Implicit)**: Can be added to instantiate specific strategies.
3. **Singleton (Concept)**: The `RateLimiter` instance typically acts as a singleton in production.

## Scalability Improvements
1. **Distributed Rate Limiting (Redis)**:
   - For a distributed architecture, store user counters in **Redis** instead of a local `ConcurrentHashMap`.
   - **Sliding Window**: Use Redis Sorted Set (`ZSET`) where the score is the timestamp.
   - **Fixed Window**: Use Redis `INCR` with the `EXPIRE` command.
2. **Horizontal Scaling**:
   - Use a Sticky Session or, more reliably, a shared state (Cache) so multiple app instances can track the same user.
3. **Performance**:
   - Use **Lua scripts** in Redis to ensure that the read-modify-write cycle is atomic.

## How to Run
```bash
# Compile and run the simulation
javac -d out src/main/java/com/ratelimiter/*.java
java -cp out com.ratelimiter.Main
```
