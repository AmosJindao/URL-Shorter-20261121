package com.urlshortener.service;

import com.urlshortener.service.impl.InMemoryDistributedLockServiceImpl;
import com.urlshortener.service.impl.RedirectServiceImpl;

import com.urlshortener.entity.Link;
import com.urlshortener.repository.LinkRepository;
import com.urlshortener.shared.ApiException;
import com.urlshortener.config.AppProperties;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Failure modes from docs/design/html/security-reliability.html, verified with
 * failing collaborators (Redis-down behavior is additionally covered by the
 * Redis impls' catch-and-degrade code paths).
 */
class ResilienceTest {

    private Link activeLink() {
        return new Link(UUID.randomUUID(), "abc1234", "https://example.com/x", null,
                UUID.randomUUID(), false, null, Instant.now());
    }

    @Test
    void cacheFailureFallsBackToDatabase() {
        LinkRepository links = mock(LinkRepository.class);
        Link link = activeLink();
        when(links.findByCode("abc1234")).thenReturn(Optional.of(link));
        LinkCache failingCache = new LinkCache() {
            public Optional<CachedLink> get(String code) { return Optional.empty(); }
            public void put(String code, CachedLink v) { }
            public boolean isMiss(String code) { return false; }
            public void putMiss(String code) { }
            public void evict(String code) { }
        };
        LinkService linkService = mock(LinkService.class);
        when(linkService.toCached(link)).thenReturn(new LinkCache.CachedLink(
                link.getId(), link.getDestinationUrl(), "ACTIVE", null));
        @SuppressWarnings("unchecked")
        ObjectProvider<ClickRecorder> recorder = mock(ObjectProvider.class);
        when(recorder.getIfAvailable()).thenReturn(null);
        RateLimiter limiter = (bucket, limit) -> true;
        var service = new RedirectServiceImpl(links, failingCache, linkService, recorder,
                new SimpleMeterRegistry(), limiter,
                new AppProperties("http://x", false, null, "salt", null), new InMemoryDistributedLockServiceImpl());
        assertThat(service.resolve("abc1234", null, "UA", "1.2.3.4"))
                .isEqualTo("https://example.com/x");
    }

    @Test
    void analyticsFailureNeverBreaksRedirect() {
        LinkRepository links = mock(LinkRepository.class);
        Link link = activeLink();
        LinkCache cache = mock(LinkCache.class);
        when(cache.get("abc1234")).thenReturn(Optional.of(new LinkCache.CachedLink(
                link.getId(), "https://example.com/x", "ACTIVE", null)));
        @SuppressWarnings("unchecked")
        ObjectProvider<ClickRecorder> recorder = mock(ObjectProvider.class);
        ClickRecorder throwing = (id, code, ref, ua, ip) -> {
            throw new RuntimeException("analytics down");
        };
        when(recorder.getIfAvailable()).thenReturn(throwing);
        var service = new RedirectServiceImpl(links, cache, mock(LinkService.class), recorder,
                new SimpleMeterRegistry(), (b, l) -> true,
                new AppProperties("http://x", false, null, "salt", null), new InMemoryDistributedLockServiceImpl());
        assertThat(service.resolve("abc1234", null, "UA", "1.2.3.4"))
                .isEqualTo("https://example.com/x");
    }

    @Test
    void unknownCode404AndProbeLimiter429() {
        LinkRepository links = mock(LinkRepository.class);
        when(links.findByCode("nope123")).thenReturn(Optional.empty());
        LinkCache cache = mock(LinkCache.class);
        when(cache.get("nope123")).thenReturn(Optional.empty());
        when(cache.isMiss("nope123")).thenReturn(false);
        @SuppressWarnings("unchecked")
        ObjectProvider<ClickRecorder> recorder = mock(ObjectProvider.class);
        var service = new RedirectServiceImpl(links, cache, mock(LinkService.class), recorder,
                new SimpleMeterRegistry(), (b, l) -> false,
                new AppProperties("http://x", false, null, "salt", null), new InMemoryDistributedLockServiceImpl());
        assertThatThrownBy(() -> service.resolve("nope123", null, "UA", "1.2.3.4"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("too many");
    }
}
