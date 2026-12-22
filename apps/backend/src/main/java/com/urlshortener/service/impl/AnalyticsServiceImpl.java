package com.urlshortener.service.impl;

import com.urlshortener.service.ClickCounter;
import com.urlshortener.service.ClickRecorder;

import com.urlshortener.repository.ClickEventRepository;
import com.urlshortener.entity.ClickEvent;

import com.urlshortener.config.AppProperties;
import com.urlshortener.shared.Hashing;
import com.urlshortener.shared.UuidV7;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

/**
 * Async click recording on a bounded executor. Failures drop the click and
 * increment a metric; they never propagate to the redirect.
 * Design: docs/design/html/algorithms.html (click counting), A6.
 */
@Service
public class AnalyticsServiceImpl implements ClickRecorder {
    private static final Logger log = LoggerFactory.getLogger(AnalyticsServiceImpl.class);

    private final ClickEventRepository clicks;
    private final AppProperties properties;
    private final MeterRegistry meters;
    private final ClickCounter counter;

    public AnalyticsServiceImpl(ClickEventRepository clicks, AppProperties properties,
                            MeterRegistry meters, ClickCounter counter) {
        this.clicks = clicks;
        this.properties = properties;
        this.meters = meters;
        this.counter = counter;
    }

    @Override
    @Async("clickExecutor")
    public void record(UUID linkId, String code, String referrer, String userAgent, String ipAddress) {
        try {
            boolean bot = isBot(userAgent);
            clicks.save(new ClickEvent(
                    UuidV7.generate(), linkId, Instant.now(),
                    referrerHost(referrer),
                    truncate(userAgent, 512),
                    ipAddress == null ? null : Hashing.sha256Hex(properties.clickIpSalt() + ipAddress),
                    bot));
            counter.increment(code);
            meters.counter("click.recorded", "bot", String.valueOf(bot)).increment();
        } catch (Exception e) {
            meters.counter("click.record.dropped").increment();
            log.warn("click recording failed for link {}: {}", linkId, e.getMessage());
        }
    }

    static boolean isBot(String userAgent) {
        if (userAgent == null) return false;
        String ua = userAgent.toLowerCase(Locale.ROOT);
        return ua.contains("bot") || ua.contains("crawler") || ua.contains("spider")
                || ua.contains("headless") || ua.contains("curl/") || ua.contains("wget");
    }

    static String referrerHost(String referrer) {
        if (referrer == null || referrer.isBlank()) return null;
        try {
            String host = URI.create(referrer).getHost();
            return host == null ? null : host.toLowerCase(Locale.ROOT);
        } catch (Exception e) {
            return null;
        }
    }

    private static String truncate(String value, int max) {
        if (value == null) return null;
        return value.length() <= max ? value : value.substring(0, max);
    }
}
