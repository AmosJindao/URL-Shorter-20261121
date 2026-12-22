package com.urlshortener.model;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record StatsResponse(
        UUID linkId, String code, long totalClicks, long todayClicks,
        List<LinkDailyStatResponse> daily,
        Map<String, Long> topReferrers,
        Map<String, Long> topUserAgents) {
}
