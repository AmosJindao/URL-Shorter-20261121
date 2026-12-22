package com.urlshortener.service;

public interface UrlValidator {
    String validateAndNormalize(String raw);
}
