package com.urlshortener.config;

import org.springframework.lang.NonNull;

import com.urlshortener.service.ApiKeyService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Protects /api/v1/** and actuator (except health). Redirect and health are public.
 * Design: docs/design/html/api.html (auth), security-reliability.html.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class ApiKeyAuthFilter extends OncePerRequestFilter {
    public static final String HEADER = "X-Api-Key";
    public static final String ATTR_KEY_ID = "apiKeyId";

    private final ApiKeyService apiKeyService;

    public ApiKeyAuthFilter(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest req) {
        String path = req.getRequestURI();
        if (path.equals("/actuator/health") || path.startsWith("/actuator/health/")) return true;
        if (path.startsWith("/api/v1/")) return false;
        if (path.startsWith("/actuator/")) return false;
        if (path.startsWith("/v3/api-docs") || path.startsWith("/swagger-ui")) return true;
        return true; // redirect and everything else: public
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req, @NonNull HttpServletResponse res, @NonNull FilterChain chain)
            throws ServletException, IOException {
        var keyId = apiKeyService.authenticate(req.getHeader(HEADER));
        if (keyId.isEmpty()) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/problem+json");
            res.getWriter().write("{\"type\":\"https://urlshortener.example/problems/unauthorized\","
                    + "\"title\":\"Unauthorized\",\"status\":401,"
                    + "\"detail\":\"Missing or invalid API key\"}");
            return;
        }
        req.setAttribute(ATTR_KEY_ID, keyId.get());
        chain.doFilter(req, res);
    }

    public static UUID requireKeyId(HttpServletRequest req) {
        Object v = req.getAttribute(ATTR_KEY_ID);
        if (v == null) throw new IllegalStateException("apiKeyId not set; auth filter not applied");
        return (UUID) v;
    }
}
