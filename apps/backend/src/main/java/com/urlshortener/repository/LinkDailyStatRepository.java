package com.urlshortener.repository;

import com.urlshortener.entity.LinkDailyStat;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LinkDailyStatRepository extends JpaRepository<LinkDailyStat, LinkDailyStat.Id> {
    List<LinkDailyStat> findByIdLinkIdAndIdStatDateBetweenOrderByIdStatDateAsc(
            UUID linkId, LocalDate from, LocalDate to);
}
