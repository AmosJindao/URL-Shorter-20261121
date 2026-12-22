package com.urlshortener.model;

import com.urlshortener.entity.ClickEvent;

import java.time.Instant;
import java.util.UUID;

/** API response for the ClickEvent entity. Never includes the IP hash. */
public record ClickEventResponse(
        UUID id,
        UUID linkId,
        Instant occurredAt,
        String referrerHost,
        String userAgent,
        boolean bot) {

    public static ClickEventResponse from(ClickEvent event) {
        return new ClickEventResponse(event.getId(), event.getLinkId(), event.getOccurredAt(),
                event.getReferrerHost(), event.getUserAgent(), event.isBot());
    }
}
