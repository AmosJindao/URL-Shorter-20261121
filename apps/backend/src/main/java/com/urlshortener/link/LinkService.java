package com.urlshortener.link;

import com.urlshortener.shared.ApiException;
import com.urlshortener.shared.AppProperties;
import com.urlshortener.shared.UuidV7;
import jakarta.persistence.EntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class LinkService {
    private final LinkRepository links;
    private final CodeGenerator codeGenerator;
    private final UrlValidator urlValidator;
    private final AliasValidator aliasValidator;
    private final LinkCache cache;
    private final AppProperties properties;
    private final EntityManager entityManager;

    public LinkService(LinkRepository links, CodeGenerator codeGenerator, UrlValidator urlValidator,
                       AliasValidator aliasValidator, LinkCache cache, AppProperties properties,
                       EntityManager entityManager) {
        this.links = links;
        this.codeGenerator = codeGenerator;
        this.urlValidator = urlValidator;
        this.aliasValidator = aliasValidator;
        this.cache = cache;
        this.properties = properties;
        this.entityManager = entityManager;
    }

    @Transactional
    public Link create(UUID ownerKeyId, LinkDtos.CreateLinkRequest request) {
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

    public LinkCache.CachedLink toCached(Link link) {
        return new LinkCache.CachedLink(link.getId(), link.getDestinationUrl(),
                link.statusAt(Instant.now()).name(), link.getExpiresAt());
    }

    public LinkDtos.LinkResponse toResponse(Link link) {
        return new LinkDtos.LinkResponse(
                link.getId(), link.getCode(),
                properties.baseUrl() + "/" + link.getCode(),
                link.getDestinationUrl(), link.getTitle(), link.isCustomAlias(),
                link.statusAt(Instant.now()).name(),
                link.getExpiresAt(), link.getCreatedAt(), link.getUpdatedAt(), link.getVersion());
    }
}
