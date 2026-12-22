package com.urlshortener.service.impl;

import com.urlshortener.service.*;

import com.urlshortener.shared.ApiException;
import org.springframework.stereotype.Component;

import java.net.IDN;
import java.net.URI;
import java.util.Set;

/** Destination URL validation. Design: docs/design/html/algorithms.html */
@Component
public class UrlValidatorImpl implements UrlValidator  {
    private static final Set<String> ALLOWED_SCHEMES = Set.of("http", "https");

    public String validateAndNormalize(String raw) {
        if (raw == null || raw.isBlank()) throw ApiException.badRequest("destinationUrl is required");
        if (raw.length() > 2048) throw ApiException.badRequest("destinationUrl exceeds 2048 characters");
        URI uri;
        try {
            uri = URI.create(raw.trim());
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("destinationUrl is not a valid URL");
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        if (!ALLOWED_SCHEMES.contains(scheme)) {
            throw ApiException.badRequest("destinationUrl scheme must be http or https");
        }
        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw ApiException.badRequest("destinationUrl must have a host");
        }
        if (uri.getUserInfo() != null) {
            throw ApiException.badRequest("destinationUrl must not contain credentials");
        }
        String host = IDN.toASCII(uri.getHost()).toLowerCase();
        StringBuilder out = new StringBuilder();
        out.append(scheme).append("://").append(host);
        if (uri.getPort() != -1) out.append(':').append(uri.getPort());
        if (uri.getRawPath() != null) out.append(uri.getRawPath());
        if (uri.getRawQuery() != null) out.append('?').append(uri.getRawQuery());
        if (uri.getRawFragment() != null) out.append('#').append(uri.getRawFragment());
        return out.toString();
    }
}
