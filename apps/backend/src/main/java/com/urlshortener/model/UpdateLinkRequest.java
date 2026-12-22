package com.urlshortener.model;

import jakarta.validation.constraints.Size;

import java.time.Instant;

public record UpdateLinkRequest(
        String destinationUrl,
        @Size(max = 200) String title,
        Boolean disabled,
        Instant expiresAt,
        Long version) {
}
