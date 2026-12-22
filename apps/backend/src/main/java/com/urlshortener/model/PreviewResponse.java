package com.urlshortener.model;

import java.time.Instant;
import java.util.UUID;

public record PreviewResponse(
        UUID id, String code, String shortUrl, String destinationUrl,
        String title, String status, Instant expiresAt) {
}
