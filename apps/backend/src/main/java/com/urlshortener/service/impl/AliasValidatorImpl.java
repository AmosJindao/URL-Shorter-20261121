package com.urlshortener.service.impl;

import com.urlshortener.service.*;

import com.urlshortener.shared.ApiException;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.regex.Pattern;

/** Custom alias rules + reserved paths. Design: docs/design/html/algorithms.html */
@Component
public class AliasValidatorImpl implements AliasValidator  {
    private static final Pattern PATTERN = Pattern.compile("[A-Za-z0-9_-]{3,32}");
    private static final Set<String> RESERVED = Set.of(
            "api", "actuator", "health", "favicon.ico", "robots.txt",
            "swagger-ui", "v3", "admin", "login", "static", "assets");

    public String validate(String alias) {
        if (alias == null || !PATTERN.matcher(alias).matches()) {
            throw ApiException.badRequest("alias must match [A-Za-z0-9_-]{3,32}");
        }
        if (RESERVED.contains(alias.toLowerCase())) {
            throw ApiException.badRequest("alias is reserved: " + alias);
        }
        return alias;
    }

    public boolean isReserved(String code) {
        return RESERVED.contains(code.toLowerCase());
    }
}
