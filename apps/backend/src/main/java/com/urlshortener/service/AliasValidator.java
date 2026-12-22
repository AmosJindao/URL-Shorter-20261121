package com.urlshortener.service;

public interface AliasValidator {
    String validate(String alias);

    boolean isReserved(String code);
}
