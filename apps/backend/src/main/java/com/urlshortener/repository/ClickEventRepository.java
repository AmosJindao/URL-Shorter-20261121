package com.urlshortener.repository;

import com.urlshortener.entity.ClickEvent;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ClickEventRepository extends JpaRepository<ClickEvent, UUID> {
    long countByLinkId(UUID linkId);

    List<ClickEvent> findByLinkIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
            UUID linkId, Instant from, Instant to);

    @Query("SELECT c FROM ClickEvent c WHERE c.occurredAt >= :from AND c.occurredAt < :to")
    List<ClickEvent> findBetween(@Param("from") Instant from, @Param("to") Instant to);
}
