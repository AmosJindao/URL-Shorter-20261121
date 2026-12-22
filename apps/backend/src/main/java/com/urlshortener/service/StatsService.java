package com.urlshortener.service;

import com.urlshortener.model.StatsResponse;

import java.time.LocalDate;
import java.util.UUID;

public interface StatsService {
    StatsResponse stats(UUID ownerKeyId, UUID linkId, LocalDate from, LocalDate to);
}
