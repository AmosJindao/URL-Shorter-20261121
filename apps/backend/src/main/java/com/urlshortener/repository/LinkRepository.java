package com.urlshortener.repository;

import com.urlshortener.entity.Link;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LinkRepository extends JpaRepository<Link, UUID> {
    Optional<Link> findByCode(String code);
    boolean existsByCode(String code);
    Optional<Link> findByIdAndOwnerKeyId(UUID id, UUID ownerKeyId);

    @Query("SELECT l FROM Link l WHERE l.ownerKeyId = :owner AND l.deletedAt IS NULL "
            + "AND (:cursorCreated IS NULL OR l.createdAt < :cursorCreated "
            + "OR (l.createdAt = :cursorCreated AND l.id < :cursorId)) "
            + "ORDER BY l.createdAt DESC, l.id DESC")
    List<Link> findPage(@Param("owner") UUID owner,
                        @Param("cursorCreated") Instant cursorCreated,
                        @Param("cursorId") UUID cursorId,
                        org.springframework.data.domain.Pageable pageable);
}
