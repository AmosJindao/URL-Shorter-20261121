package com.urlshortener.service.impl;

import com.urlshortener.service.*;

import com.urlshortener.repository.ClickEventRepository;
import com.urlshortener.repository.LinkDailyStatRepository;
import com.urlshortener.entity.ClickEvent;
import com.urlshortener.entity.LinkDailyStat;

import com.urlshortener.model.LinkDailyStatResponse;
import com.urlshortener.model.StatsResponse;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.urlshortener.entity.Link;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** Stats read model: totals, daily series, top referrers/UAs. Design: api.html */
@Service
public class StatsServiceImpl implements StatsService  {
    private final LinkService linkService;
    private final ClickEventRepository clicks;
    private final LinkDailyStatRepository dailyStats;
    private final ClickCounter counter;
    private final ObjectMapper mapper;

    public StatsServiceImpl(LinkService linkService, ClickEventRepository clicks,
                        LinkDailyStatRepository dailyStats, ClickCounter counter,
                        ObjectMapper mapper) {
        this.linkService = linkService;
        this.clicks = clicks;
        this.dailyStats = dailyStats;
        this.counter = counter;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public StatsResponse stats(UUID ownerKeyId, UUID linkId, LocalDate from, LocalDate to) {
        Link link = linkService.getOwned(ownerKeyId, linkId);
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate effectiveTo = to == null ? today : to;
        LocalDate effectiveFrom = from == null ? effectiveTo.minusDays(29) : from;

        List<LinkDailyStat> aggregated = dailyStats
                .findByIdLinkIdAndIdStatDateBetweenOrderByIdStatDateAsc(
                        linkId, effectiveFrom, effectiveTo);
        Map<LocalDate, LinkDailyStatResponse> byDate = new LinkedHashMap<>();
        aggregated.forEach(s -> byDate.put(s.getId().getStatDate(),
                LinkDailyStatResponse.from(s)));

        // Merge today's raw events (not yet aggregated) for near-real-time stats.
        Instant todayStart = today.atStartOfDay(ZoneOffset.UTC).toInstant();
        List<ClickEvent> todayEvents = clicks
                .findByLinkIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
                        linkId, todayStart, todayStart.plusSeconds(24 * 3600));
        if (!effectiveFrom.isAfter(today) && !effectiveTo.isBefore(today) && !todayEvents.isEmpty()) {
            long uniques = todayEvents.stream().map(ClickEvent::getIpHash)
                    .filter(h -> h != null).distinct().count();
            byDate.put(today, new LinkDailyStatResponse(linkId, today, todayEvents.size(), uniques));
        }

        List<LinkDailyStatResponse> daily = new ArrayList<>(byDate.values());
        daily.sort(Comparator.comparing(LinkDailyStatResponse::date));

        Instant rangeFrom = effectiveFrom.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant rangeTo = effectiveTo.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        List<ClickEvent> rangeEvents = clicks
                .findByLinkIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
                        linkId, rangeFrom, rangeTo);

        return new StatsResponse(
                linkId, link.getCode(),
                clicks.countByLinkId(linkId),
                counter.todayCount(link.getCode()),
                daily,
                top(rangeEvents.stream().map(ClickEvent::getReferrerHost).toList()),
                top(rangeEvents.stream().map(ClickEvent::getUserAgent).toList()));
    }

    private Map<String, Long> top(List<String> values) {
        return values.stream()
                .filter(v -> v != null && !v.isBlank())
                .collect(Collectors.groupingBy(v -> v, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(10)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }
}
