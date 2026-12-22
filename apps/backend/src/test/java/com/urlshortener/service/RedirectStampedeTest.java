package com.urlshortener.service;

import com.urlshortener.config.AppProperties;
import com.urlshortener.entity.Link;
import com.urlshortener.repository.LinkRepository;
import com.urlshortener.service.impl.InMemoryDistributedLockServiceImpl;
import com.urlshortener.service.impl.InMemoryLinkCacheImpl;
import com.urlshortener.service.impl.RedirectServiceImpl;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Cache stampede: many concurrent redirects for one uncached code must hit
 * the database once — the lock holder loads and fills the cache, the rest wait.
 */
class RedirectStampedeTest {

    @Test
    void concurrentMissesHitDbOnce() throws Exception {
        Link link = new Link(UUID.randomUUID(), "hot1234", "https://example.com/hot", null,
                UUID.randomUUID(), false, null, Instant.now());
        AtomicInteger dbReads = new AtomicInteger();
        LinkRepository links = mock(LinkRepository.class);
        when(links.findByCode("hot1234")).thenAnswer(invocation -> {
            dbReads.incrementAndGet();
            Thread.sleep(150); // slow DB: without the lock everyone piles in
            return Optional.of(link);
        });
        LinkService linkService = mock(LinkService.class);
        when(linkService.toCached(link)).thenReturn(new LinkCache.CachedLink(
                link.getId(), link.getDestinationUrl(), "ACTIVE", null));
        @SuppressWarnings("unchecked")
        ObjectProvider<ClickRecorder> recorder = mock(ObjectProvider.class);
        when(recorder.getIfAvailable()).thenReturn(null);

        var service = new RedirectServiceImpl(links, new InMemoryLinkCacheImpl(), linkService,
                recorder, new SimpleMeterRegistry(), (bucket, limit) -> true,
                new AppProperties("http://x", false, null, "salt", null),
                new InMemoryDistributedLockServiceImpl());

        int threads = 32;
        try (var pool = Executors.newFixedThreadPool(threads)) {
            List<Callable<String>> tasks = java.util.stream.IntStream.range(0, threads)
                    .mapToObj(i -> (Callable<String>) () ->
                            service.resolve("hot1234", null, "UA", "1.2.3.4"))
                    .toList();
            var results = pool.invokeAll(tasks);
            for (var result : results) {
                assertThat(result.get()).isEqualTo("https://example.com/hot");
            }
        }
        assertThat(dbReads.get()).isEqualTo(1);
    }

    @Test
    void lockIsExclusiveAndReleased() {
        var lock = new InMemoryDistributedLockServiceImpl();
        var first = lock.tryLock("lock:link:x", java.time.Duration.ofSeconds(5));
        assertThat(first).isPresent();
        assertThat(lock.tryLock("lock:link:x", java.time.Duration.ofSeconds(5))).isEmpty();
        first.get().close();
        assertThat(lock.tryLock("lock:link:x", java.time.Duration.ofSeconds(5))).isPresent();
    }
}
