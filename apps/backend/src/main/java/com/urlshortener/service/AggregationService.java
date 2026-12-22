package com.urlshortener.service;

import java.time.LocalDate;

public interface AggregationService {
    void aggregateYesterday();

    void aggregate(LocalDate date);
}
