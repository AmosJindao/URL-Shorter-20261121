package com.urlshortener.service.impl;

import com.urlshortener.service.*;

import com.urlshortener.entity.Link;
import com.urlshortener.repository.LinkRepository;
import com.urlshortener.shared.ApiException;
import com.urlshortener.config.AppProperties;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Redirect hot path: cache-aside, 302/404/410, negative cache, DB fallback.
 * Analytics is enqueued after the decision and can never break the redirect.
 * Design: docs/design/html/cache.html, architecture.html
 */
@Service
public class RedirectServiceImpl implements RedirectService  {
    private final LinkRepository links;
    private final LinkCache cache;
    private final LinkService linkService;
    private final ObjectProvider<ClickRecorder> clickRecorder;
    private final MeterRegistry meters;
    private final RateLimiter rateLimiter;
    private final AppProperties properties;
    private final DistributedLockService distributedLock;

    private static final Duration LOCK_TTL = Duration.ofSeconds(5);
    private static final Duration LOCK_WAIT = Duration.ofSeconds(6);
    private static final long LOCK_POLL_MS = 25;

    public RedirectServiceImpl(LinkRepository links, LinkCache cache, LinkService linkService,
                           ObjectProvider<ClickRecorder> clickRecorder, MeterRegistry meters,
                           RateLimiter rateLimiter, AppProperties properties,
                           DistributedLockService distributedLock) {
        this.links = links;
        this.cache = cache;
        this.linkService = linkService;
        this.clickRecorder = clickRecorder;
        this.meters = meters;
        this.rateLimiter = rateLimiter;
        this.properties = properties;
        this.distributedLock = distributedLock;
    }

    @Transactional(readOnly = true)
    public String resolve(String code, String referrer, String userAgent, String ip) {
        Optional<LinkCache.CachedLink> cached = cache.get(code);
        if (cached.isPresent()) {
            meters.counter("redirect.cache", "result", "hit").increment();
            return decide(code, cached.get(), referrer, userAgent, ip);
        }
        if (cache.isMiss(code)) {
            meters.counter("redirect.cache", "result", "negative-hit").increment();
            throw ApiException.notFound("unknown code: " + code);
        }
        meters.counter("redirect.cache", "result", "miss").increment();
        return loadUnderLock(code, referrer, userAgent, ip);
    }

    /**
     * Cache-stampede protection: exactly one request per code takes the
     * distributed lock, reads the database, and fills the cache. Every other
     * request waits, polling the cache, and then serves from the filled
     * cache — so a hot code expiring from cache cannot stampede the DB.
     * If the wait expires (lock holder died / Redis down), fall back to a
     * direct DB read rather than failing the redirect.
     */
    private String loadUnderLock(String code, String referrer, String userAgent, String ip) {
        long deadline = System.nanoTime() + LOCK_WAIT.toNanos();
        while (true) {
            Optional<DistributedLockService.LockHandle> lock =
                    distributedLock.tryLock("lock:link:" + code, LOCK_TTL);
            if (lock.isPresent()) {
                try (DistributedLockService.LockHandle handle = lock.get()) {
                    // Double-check: another request may have filled the cache
                    // between our first check and acquiring the lock.
                    Optional<LinkCache.CachedLink> cached = cache.get(code);
                    if (cached.isPresent()) {
                        return decide(code, cached.get(), referrer, userAgent, ip);
                    }
                    if (cache.isMiss(code)) {
                        throw ApiException.notFound("unknown code: " + code);
                    }
                    return loadFromDbAndCache(code, referrer, userAgent, ip);
                }
            }
            // Someone else is loading: wait, then read the filled cache.
            if (System.nanoTime() >= deadline) {
                meters.counter("redirect.lock", "result", "wait-timeout").increment();
                return loadFromDbAndCache(code, referrer, userAgent, ip);
            }
            sleepQuietly();
            Optional<LinkCache.CachedLink> cached = cache.get(code);
            if (cached.isPresent()) {
                meters.counter("redirect.lock", "result", "waited-hit").increment();
                return decide(code, cached.get(), referrer, userAgent, ip);
            }
            if (cache.isMiss(code)) {
                throw ApiException.notFound("unknown code: " + code);
            }
        }
    }

    private String loadFromDbAndCache(String code, String referrer, String userAgent, String ip) {
        Optional<Link> found = links.findByCode(code);
        if (found.isEmpty()) {
            cache.putMiss(code);
            // Enumeration brake: successful redirects are never limited,
            // unknown-code probing is (design: algorithms.html).
            try {
                if (!rateLimiter.tryAcquire("miss404:" + ip, properties.rateLimit().miss404PerMinute())) {
                    throw ApiException.tooManyRequests("too many unknown-code requests");
                }
            } catch (RateLimiter.Unavailable ignored) {
                // Redirect path fails open for the probe limiter.
            }
            throw ApiException.notFound("unknown code: " + code);
        }
        Link link = found.get();
        LinkCache.CachedLink value = linkService.toCached(link);
        cache.put(code, value);
        return decide(code, value, referrer, userAgent, ip);
    }

    private void sleepQuietly() {
        try {
            Thread.sleep(LOCK_POLL_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String decide(String code, LinkCache.CachedLink value,
                          String referrer, String userAgent, String ip) {
        boolean expired = value.expiresAt() != null && !value.expiresAt().isAfter(Instant.now());
        if (!"ACTIVE".equals(value.status()) || expired) {
            throw ApiException.gone("link is no longer available: " + code);
        }
        ClickRecorder recorder = clickRecorder.getIfAvailable();
        if (recorder != null) {
            try {
                recorder.record(value.linkId(), code, referrer, userAgent, ip);
            } catch (Exception ignored) {
                meters.counter("click.record.dropped").increment();
            }
        }
        meters.counter("redirect.success").increment();
        return value.destinationUrl();
    }
}
