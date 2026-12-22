package com.urlshortener.service;

public interface RedirectService {
    String resolve(String code, String referrer, String userAgent, String ip);
}
