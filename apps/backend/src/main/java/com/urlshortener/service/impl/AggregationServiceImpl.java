package com.urlshortener.service.impl;

import com.urlshortener.service.*;

import com.urlshortener.repository.ClickEventRepository;
import com.urlshortener.repository.LinkDailyStatRepository;
import com.urlshortener.entity.ClickEvent;
import com.urlshortener.entity.LinkDailyStat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Daily aggregation click_events -> link_daily_stats. Idempotent: re-running a
 * day recomputes and overwrites identical rows. Design: data-model.html
 */
@Service
public class AggregationServiceImpl implements AggregationService  {
    private final ClickEventRepository clicks;
    private final LinkDailyStatRepository dailyStats;
    private final ObjectMapper mapper;

    public AggregationServiceImpl(ClickEventRepository clicks, LinkDailyStatRepository dailyStats,
                              ObjectMapper mapper) {
        this.clicks = clicks;
        this.dailyStats = dailyStats;
        this.mapper = mapper;
    }

    @Scheduled(cron = "0 15 0 * * *", zone = "UTC")
    @Transactional
    public void aggregateYesterday() {
        aggregate(LocalDate.now(ZoneOffset.UTC).minusDays(1));
    }

    @Transactional
    public void aggregate(LocalDate date) {
        Instant from = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        List<ClickEvent> events = clicks.findBetween(from, to);
        Map<UUID, List<ClickEvent>> byLink = events.stream()
                .collect(Collectors.groupingBy(ClickEvent::getLinkId));
        byLink.forEach((linkId, linkEvents) -> {
            long uniques = linkEvents.stream()
                    .map(ClickEvent::getIpHash)
                    .filter(h -> h != null)
                    .distinct()
                    .count();
            dailyStats.save(new LinkDailyStat(
                    linkId, date, linkEvents.size(), uniques,
                    topJson(linkEvents.stream().map(ClickEvent::getReferrerHost).toList()),
                    topJson(linkEvents.stream().map(ClickEvent::getUserAgent).toList())));
        });
    }

    private String topJson(List<String> values) {
        Map<String, Long> counts = values.stream()
                .filter(v -> v != null && !v.isBlank())
                .collect(Collectors.groupingBy(v -> v, Collectors.counting()));
        Map<String, Long> top = counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
        try {
            return mapper.writeValueAsString(top);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
