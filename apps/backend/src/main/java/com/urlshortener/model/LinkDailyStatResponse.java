package com.urlshortener.model;

import com.urlshortener.entity.LinkDailyStat;

import java.time.LocalDate;
import java.util.UUID;

/** API response for the LinkDailyStat entity. */
public record LinkDailyStatResponse(
        UUID linkId,
        LocalDate date,
        long clicks,
        long uniqueVisitors) {

    public static LinkDailyStatResponse from(LinkDailyStat stat) {
        return new LinkDailyStatResponse(stat.getId().getLinkId(), stat.getId().getStatDate(),
                stat.getClicks(), stat.getUniqueVisitors());
    }
}
