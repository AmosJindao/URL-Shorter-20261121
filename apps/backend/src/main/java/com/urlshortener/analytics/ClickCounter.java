package com.urlshortener.analytics;

import java.time.LocalDate;

/** Near-real-time daily click counter. Design: docs/design/html/cache.html */
public interface ClickCounter {
    void increment(String code);

    long todayCount(String code);

    long count(String code, LocalDate date);
}
