package com.urlshortener.service;

/** Fixed-window rate limiter. Design: docs/design/html/algorithms.html */
public interface RateLimiter {
    /** @return true if the request is allowed (and counted). */
    boolean tryAcquire(String bucket, int limitPerMinute);

    class Unavailable extends RuntimeException {
        public Unavailable(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
