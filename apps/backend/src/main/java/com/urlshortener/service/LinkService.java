package com.urlshortener.service;

import com.urlshortener.entity.Link;
import com.urlshortener.model.CreateLinkRequest;
import com.urlshortener.model.LinkPage;
import com.urlshortener.model.LinkResponse;
import com.urlshortener.model.UpdateLinkRequest;

import java.util.UUID;

public interface LinkService {
    Link create(UUID ownerKeyId, CreateLinkRequest request);

    Link createIdempotent(UUID ownerKeyId, CreateLinkRequest request, String idemKey);

    Link getOwned(UUID ownerKeyId, UUID id);

    LinkPage list(UUID ownerKeyId, String cursor, Integer limit);

    Link update(UUID ownerKeyId, UUID id, UpdateLinkRequest request);

    void delete(UUID ownerKeyId, UUID id);

    LinkCache.CachedLink toCached(Link link);

    LinkResponse toResponse(Link link);
}
