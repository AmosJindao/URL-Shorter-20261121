package com.urlshortener.service;

import com.urlshortener.repository.ClickEventRepository;
import com.urlshortener.repository.LinkDailyStatRepository;
import com.urlshortener.entity.ClickEvent;
import com.urlshortener.entity.LinkDailyStat;

import com.urlshortener.shared.UuidV7;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AggregationServiceTest {
    @Autowired ClickEventRepository clicks;
    @Autowired LinkDailyStatRepository dailyStats;
    @Autowired AggregationService aggregation;

    @Test
    void aggregatesAndIsIdempotent() {
        UUID linkId = UuidV7.generate();
        LocalDate date = LocalDate.now(ZoneOffset.UTC).minusDays(2);
        Instant noon = date.atTime(12, 0).toInstant(ZoneOffset.UTC);
        clicks.save(new ClickEvent(UuidV7.generate(), linkId, noon, "a.com", "UA1", "hash1", false));
        clicks.save(new ClickEvent(UuidV7.generate(), linkId, noon, "a.com", "UA1", "hash1", false));
        clicks.save(new ClickEvent(UuidV7.generate(), linkId, noon, "b.com", "UA2", "hash2", false));

        aggregation.aggregate(date);
        var stat = dailyStats.findById(new LinkDailyStat.Id(linkId, date)).orElseThrow();
        assertThat(stat.getClicks()).isEqualTo(3);
        assertThat(stat.getUniqueVisitors()).isEqualTo(2);
        assertThat(stat.getTopReferrers()).contains("a.com");

        aggregation.aggregate(date);
        var again = dailyStats.findById(new LinkDailyStat.Id(linkId, date)).orElseThrow();
        assertThat(again.getClicks()).isEqualTo(3);
    }
}
