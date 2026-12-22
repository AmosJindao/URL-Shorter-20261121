package com.urlshortener.controller;

import com.urlshortener.service.RedirectService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class RedirectController {
    private final RedirectService redirectService;

    public RedirectController(RedirectService redirectService) {
        this.redirectService = redirectService;
    }

    @GetMapping("/{code:[A-Za-z0-9_-]{3,32}}")
    public ResponseEntity<Void> redirect(@PathVariable String code, HttpServletRequest req) {
        String destination = redirectService.resolve(code,
                req.getHeader("Referer"),
                req.getHeader("User-Agent"),
                clientIp(req));
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(destination));
        headers.setCacheControl(CacheControl.noCache().cachePrivate());
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    static String clientIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }
}
