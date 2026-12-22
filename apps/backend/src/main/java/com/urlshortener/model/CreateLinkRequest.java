package com.urlshortener.model;

import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateLinkRequest(
        String destinationUrl,
        String alias,
        @Size(max = 200) String title,
        Instant expiresAt) {
}
