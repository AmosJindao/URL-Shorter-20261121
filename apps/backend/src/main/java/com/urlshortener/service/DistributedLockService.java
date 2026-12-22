package com.urlshortener.service;

import java.time.Duration;
import java.util.Optional;

/**
 * Distributed lock for cache-stampede protection: on a cache miss, one
 * request loads from the database and fills the cache while the others wait
 * and then read the filled cache, instead of all hitting the database.
 * Design: docs/design/html/cache.html (lock:link:{code}, 5s TTL).
 */
public interface DistributedLockService {

    /** A held lock; close() releases it (token-checked, safe to call once). */
    interface LockHandle extends AutoCloseable {
        @Override
        void close();
    }

    /**
     * Try to acquire the lock for {@code key} with the given TTL.
     *
     * @return the handle if acquired, empty if another holder has it
     */
    Optional<LockHandle> tryLock(String key, Duration ttl);
}
