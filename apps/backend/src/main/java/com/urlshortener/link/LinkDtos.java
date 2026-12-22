package com.urlshortener.link;

import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class LinkDtos {
    private LinkDtos() {
    }

    public record CreateLinkRequest(
            String destinationUrl,
            String alias,
            @Size(max = 200) String title,
            Instant expiresAt) {
    }

    public record UpdateLinkRequest(
            String destinationUrl,
            @Size(max = 200) String title,
            Boolean disabled,
            Instant expiresAt,
            Long version) {
    }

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
    }

    public record LinkPage(List<LinkResponse> items, String nextCursor) {
    }

    public record ImportRequest(List<CreateLinkRequest> links) {
    }

    public record ImportResult(int index, boolean created, LinkResponse link, String error) {
    }

    public record ImportResponse(List<ImportResult> results) {
    }

    public record PreviewResponse(
            UUID id, String code, String shortUrl, String destinationUrl,
            String title, String status, Instant expiresAt) {
    }
}
