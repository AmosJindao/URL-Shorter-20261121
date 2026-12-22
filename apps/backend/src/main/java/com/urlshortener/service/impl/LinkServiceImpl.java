package com.urlshortener.service.impl;

import java.util.Objects;

import com.urlshortener.service.*;

import com.urlshortener.repository.LinkRepository;
import com.urlshortener.repository.IdempotencyKeyRepository;
import com.urlshortener.entity.Link;
import com.urlshortener.entity.IdempotencyKey;

import com.urlshortener.model.CreateLinkRequest;
import com.urlshortener.model.UpdateLinkRequest;
import com.urlshortener.model.LinkResponse;
import com.urlshortener.model.LinkPage;

import com.urlshortener.shared.ApiException;
import com.urlshortener.config.AppProperties;
import com.urlshortener.shared.Hashing;
import com.urlshortener.shared.UuidV7;
import jakarta.persistence.EntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class LinkServiceImpl implements LinkService  {
    private final LinkRepository links;
    private final CodeGenerator codeGenerator;
    private final UrlValidator urlValidator;
    private final AliasValidator aliasValidator;
    private final LinkCache cache;
    private final AppProperties properties;
    private final EntityManager entityManager;
    private final IdempotencyKeyRepository idempotencyKeys;

    public LinkServiceImpl(LinkRepository links, CodeGenerator codeGenerator, UrlValidator urlValidator,
                       AliasValidator aliasValidator, LinkCache cache, AppProperties properties,
                       EntityManager entityManager, IdempotencyKeyRepository idempotencyKeys) {
        this.links = links;
        this.codeGenerator = codeGenerator;
        this.urlValidator = urlValidator;
        this.aliasValidator = aliasValidator;
        this.cache = cache;
        this.properties = properties;
        this.entityManager = entityManager;
        this.idempotencyKeys = idempotencyKeys;
    }

    @Transactional
    public Link create(UUID ownerKeyId, CreateLinkRequest request) {
        String destination = urlValidator.validateAndNormalize(request.destinationUrl());
        if (request.expiresAt() != null && !request.expiresAt().isAfter(Instant.now())) {
            throw ApiException.badRequest("expiresAt must be in the future");
        }
        boolean custom = request.alias() != null && !request.alias().isBlank();
        String code = custom ? aliasValidator.validate(request.alias()) : nextGeneratedCode();
        if (links.existsByCode(code)) {
            throw ApiException.conflict("code already exists: " + code);
        }
        Link link = new Link(UuidV7.generate(), code, destination, request.title(),
                ownerKeyId, custom, request.expiresAt(), Instant.now());
        try {
            links.saveAndFlush(link);
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("code already exists: " + code);
        }
        cache.put(code, toCached(link));
        return link;
    }

    /**
     * Idempotent create: same Idempotency-Key + same body replays the original
     * link for 24h; same key + different body is a 409. Design: api.html
     */
    @Transactional
    public Link createIdempotent(UUID ownerKeyId, CreateLinkRequest request, String idemKey) {
        if (idemKey == null || idemKey.isBlank()) {
            return create(ownerKeyId, request);
        }
        if (idemKey.length() > 200) throw ApiException.badRequest("Idempotency-Key too long");
        String requestHash = Hashing.sha256Hex(
                request.destinationUrl() + "|" + request.alias() + "|"
                        + request.title() + "|" + request.expiresAt());
        var existing = idempotencyKeys.findById(new IdempotencyKey.Id(ownerKeyId, idemKey));
        if (existing.isPresent()
                && existing.get().getCreatedAt().isAfter(Instant.now().minusSeconds(24 * 3600))) {
            if (!existing.get().getRequestHash().equals(requestHash)) {
                throw ApiException.conflict("Idempotency-Key already used with a different request body");
            }
            return links.findById(Objects.requireNonNull(existing.get().getLinkId()))
                    .orElseThrow(() -> ApiException.notFound("idempotent link no longer exists"));
        }
        Link link = create(ownerKeyId, request);
        idempotencyKeys.save(new IdempotencyKey(ownerKeyId, idemKey, requestHash,
                link.getId(), Instant.now()));
        return link;
    }

    private String nextGeneratedCode() {
        // Sequence is the uniqueness source; scramble makes codes non-enumerable.
        // Retry loop guards the (rare) collision with a custom alias in the same namespace.
        for (int attempt = 0; attempt < 10; attempt++) {
            Number seq = (Number) entityManager
                    .createNativeQuery("SELECT nextval('link_code_seq')")
                    .getSingleResult();
            String code = codeGenerator.encode(seq.longValue());
            if (!links.existsByCode(code)) return code;
        }
        throw ApiException.unavailable("could not allocate a short code");
    }

    @Transactional(readOnly = true)
    public Link getOwned(UUID ownerKeyId, UUID id) {
        return links.findByIdAndOwnerKeyId(id, ownerKeyId)
                .filter(l -> l.getDeletedAt() == null)
                .orElseThrow(() -> ApiException.notFound("link not found: " + id));
    }

    @Transactional(readOnly = true)
    public LinkPage list(UUID ownerKeyId, String cursor, Integer limit) {
        int pageSize = limit == null ? 20 : Math.max(1, Math.min(100, limit));
        Instant cursorCreated = null;
        UUID cursorId = null;
        if (cursor != null && !cursor.isBlank()) {
            try {
                String decoded = new String(java.util.Base64.getUrlDecoder().decode(cursor),
                        java.nio.charset.StandardCharsets.UTF_8);
                String[] parts = decoded.split("\\|", 2);
                cursorCreated = Instant.parse(parts[0]);
                cursorId = UUID.fromString(parts[1]);
            } catch (Exception e) {
                throw ApiException.badRequest("invalid cursor");
            }
        }
        var rows = links.findPage(ownerKeyId, cursorCreated, cursorId,
                org.springframework.data.domain.PageRequest.of(0, pageSize + 1));
        boolean hasMore = rows.size() > pageSize;
        var page = hasMore ? rows.subList(0, pageSize) : rows;
        String nextCursor = null;
        if (hasMore && !page.isEmpty()) {
            Link last = page.get(page.size() - 1);
            String raw = last.getCreatedAt().toString() + "|" + last.getId();
            nextCursor = java.util.Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        return new LinkPage(page.stream().map(this::toResponse).toList(), nextCursor);
    }

    @Transactional
    public Link update(UUID ownerKeyId, UUID id, UpdateLinkRequest request) {
        Link link = getOwned(ownerKeyId, id);
        if (request.version() != null && request.version() != link.getVersion()) {
            throw ApiException.conflict("stale version; reload and retry");
        }
        if (request.destinationUrl() != null) {
            link.setDestinationUrl(urlValidator.validateAndNormalize(request.destinationUrl()));
        }
        if (request.title() != null) link.setTitle(request.title());
        if (request.disabled() != null) link.setDisabled(request.disabled());
        if (request.expiresAt() != null) link.setExpiresAt(request.expiresAt());
        link.setUpdatedAt(Instant.now());
        links.saveAndFlush(link);
        cache.put(link.getCode(), toCached(link));
        return link;
    }

    @Transactional
    public void delete(UUID ownerKeyId, UUID id) {
        Link link = getOwned(ownerKeyId, id);
        link.setDeletedAt(Instant.now());
        link.setUpdatedAt(Instant.now());
        links.saveAndFlush(link);
        cache.put(link.getCode(), toCached(link));
    }

    public LinkCache.CachedLink toCached(Link link) {
        return new LinkCache.CachedLink(link.getId(), link.getDestinationUrl(),
                link.statusAt(Instant.now()).name(), link.getExpiresAt());
    }

    public LinkResponse toResponse(Link link) {
        return LinkResponse.from(link, properties.baseUrl());
    }
}
