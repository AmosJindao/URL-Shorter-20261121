package com.urlshortener.controller;

import java.util.Objects;

import com.urlshortener.service.LinkService;
import com.urlshortener.entity.Link;

import com.urlshortener.model.CreateLinkRequest;
import com.urlshortener.model.UpdateLinkRequest;
import com.urlshortener.model.LinkResponse;
import com.urlshortener.model.LinkPage;
import com.urlshortener.model.ImportRequest;
import com.urlshortener.model.ImportResult;
import com.urlshortener.model.ImportResponse;
import com.urlshortener.model.PreviewResponse;

import com.urlshortener.config.ApiKeyAuthFilter;
import com.urlshortener.shared.ApiException;
import com.urlshortener.config.AppProperties;
import com.urlshortener.service.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/links")
public class LinkController {
    private final LinkService linkService;
    private final RateLimiter rateLimiter;
    private final AppProperties properties;

    public LinkController(LinkService linkService, RateLimiter rateLimiter, AppProperties properties) {
        this.linkService = linkService;
        this.rateLimiter = rateLimiter;
        this.properties = properties;
    }

    @PostMapping
    public ResponseEntity<LinkResponse> create(
            @Valid @RequestBody CreateLinkRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            HttpServletRequest req) {
        UUID owner = ApiKeyAuthFilter.requireKeyId(req);
        try {
            if (!rateLimiter.tryAcquire("create:" + owner, properties.rateLimit().createPerMinute())) {
                throw ApiException.tooManyRequests("create rate limit exceeded");
            }
        } catch (RateLimiter.Unavailable e) {
            // Fail closed for creation when the limiter is down (design: cache.html).
            throw ApiException.unavailable("rate limiter unavailable; try again shortly");
        }
        Link link = linkService.createIdempotent(owner, request, idempotencyKey);
        return ResponseEntity
                .created(Objects.requireNonNull(URI.create("/api/v1/links/" + link.getId())))
                .body(linkService.toResponse(link));
    }

    /**
     * Brownfield addition (TASK-28): bulk import reusing the existing create
     * path. Per-row results; one bad row does not fail the batch.
     */
    @PostMapping("/import")
    public ImportResponse importLinks(
            @Valid @RequestBody ImportRequest request, HttpServletRequest req) {
        UUID owner = ApiKeyAuthFilter.requireKeyId(req);
        if (request.links() == null || request.links().isEmpty() || request.links().size() > 100) {
            throw ApiException.badRequest("links must contain 1..100 items");
        }
        java.util.List<ImportResult> results = new java.util.ArrayList<>();
        for (int i = 0; i < request.links().size(); i++) {
            try {
                Link link = linkService.create(owner, request.links().get(i));
                results.add(new ImportResult(i, true, linkService.toResponse(link), null));
            } catch (ApiException e) {
                results.add(new ImportResult(i, false, null, e.getMessage()));
            }
        }
        return new ImportResponse(results);
    }

    /**
     * Ambiguous-requirement slice (TASK-29, assumption A7): "make links
     * smarter" interpreted as a safe preview of where a link goes, for the
     * owner only. Explicitly NOT built: fetching/scraping the destination,
     * public preview pages, QR codes.
     */
    @GetMapping("/{id}/preview")
    public PreviewResponse preview(@PathVariable UUID id, HttpServletRequest req) {
        UUID owner = ApiKeyAuthFilter.requireKeyId(req);
        Link link = linkService.getOwned(owner, id);
        var response = linkService.toResponse(link);
        return new PreviewResponse(link.getId(), link.getCode(), response.shortUrl(),
                link.getDestinationUrl(), link.getTitle(), response.status(), link.getExpiresAt());
    }

    @GetMapping
    public LinkPage list(
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false) Integer limit,
            HttpServletRequest req) {
        UUID owner = ApiKeyAuthFilter.requireKeyId(req);
        return linkService.list(owner, cursor, limit);
    }

    @GetMapping("/{id}")
    public LinkResponse get(@PathVariable UUID id, HttpServletRequest req) {
        UUID owner = ApiKeyAuthFilter.requireKeyId(req);
        return linkService.toResponse(linkService.getOwned(owner, id));
    }

    @PatchMapping("/{id}")
    public LinkResponse update(@PathVariable UUID id,
                                        @Valid @RequestBody UpdateLinkRequest request,
                                        HttpServletRequest req) {
        UUID owner = ApiKeyAuthFilter.requireKeyId(req);
        return linkService.toResponse(linkService.update(owner, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, HttpServletRequest req) {
        UUID owner = ApiKeyAuthFilter.requireKeyId(req);
        linkService.delete(owner, id);
        return ResponseEntity.noContent().build();
    }
}
