package com.urlshortener.analytics;

import java.util.UUID;

/** Fire-and-forget click recording; must never fail or slow a redirect. */
public interface ClickRecorder {
    void record(UUID linkId, String code, String referrer, String userAgent, String ipAddress);
}
