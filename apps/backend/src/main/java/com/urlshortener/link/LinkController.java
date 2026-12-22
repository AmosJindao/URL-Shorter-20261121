package com.urlshortener.link;

import com.urlshortener.identity.ApiKeyAuthFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/links")
public class LinkController {
    private final LinkService linkService;

    public LinkController(LinkService linkService) {
        this.linkService = linkService;
    }

    @PostMapping
    public ResponseEntity<LinkDtos.LinkResponse> create(
            @Valid @RequestBody LinkDtos.CreateLinkRequest request, HttpServletRequest req) {
        UUID owner = ApiKeyAuthFilter.requireKeyId(req);
        Link link = linkService.create(owner, request);
        return ResponseEntity
                .created(URI.create("/api/v1/links/" + link.getId()))
                .body(linkService.toResponse(link));
    }
}
