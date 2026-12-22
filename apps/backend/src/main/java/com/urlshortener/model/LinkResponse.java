package com.urlshortener.model;

import com.urlshortener.entity.Link;

import java.time.Instant;
import java.util.UUID;

/** API response for the Link entity (entity is never exposed directly). */
public record LinkResponse(
        UUID id,
        String code,
        String shortUrl,
        String destinationUrl,
        String title,
        boolean customAlias,
        String status,
        Instant expiresAt,
        Instant createdAt,
        Instant updatedAt,
        long version) {

    public static LinkResponse from(Link link, String baseUrl) {
        return new LinkResponse(
                link.getId(), link.getCode(),
                baseUrl + "/" + link.getCode(),
                link.getDestinationUrl(), link.getTitle(), link.isCustomAlias(),
                link.statusAt(Instant.now()).name(),
                link.getExpiresAt(), link.getCreatedAt(), link.getUpdatedAt(),
                link.getVersion());
    }
}
