package com.urlshortener.redirect;

import com.urlshortener.analytics.ClickRecorder;
import com.urlshortener.link.Link;
import com.urlshortener.link.LinkCache;
import com.urlshortener.link.LinkRepository;
import com.urlshortener.link.LinkService;
import com.urlshortener.shared.ApiException;
import com.urlshortener.shared.AppProperties;
import com.urlshortener.shared.RateLimiter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Redirect hot path: cache-aside, 302/404/410, negative cache, DB fallback.
 * Analytics is enqueued after the decision and can never break the redirect.
 * Design: docs/design/html/cache.html, architecture.html
 */
@Service
public class RedirectService {
    private final LinkRepository links;
    private final LinkCache cache;
    private final LinkService linkService;
    private final ObjectProvider<ClickRecorder> clickRecorder;
    private final MeterRegistry meters;
    private final RateLimiter rateLimiter;
    private final AppProperties properties;

    public RedirectService(LinkRepository links, LinkCache cache, LinkService linkService,
                           ObjectProvider<ClickRecorder> clickRecorder, MeterRegistry meters,
                           RateLimiter rateLimiter, AppProperties properties) {
        this.links = links;
        this.cache = cache;
        this.linkService = linkService;
        this.clickRecorder = clickRecorder;
        this.meters = meters;
        this.rateLimiter = rateLimiter;
        this.properties = properties;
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
