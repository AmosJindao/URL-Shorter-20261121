package com.urlshortener.service.impl;

import com.urlshortener.service.*;



import com.urlshortener.shared.ApiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValidatorsTest {
    private final UrlValidator urls = new UrlValidatorImpl();
    private final AliasValidator aliases = new AliasValidatorImpl();

    @ParameterizedTest
    @ValueSource(strings = {
            "https://example.com/path?q=1#frag",
            "http://sub.example.co.uk:8080/a",
            "https://example.com"})
    void validUrls(String url) {
        assertThat(urls.validateAndNormalize(url)).startsWith("http");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "javascript:alert(1)", "data:text/html,hi", "file:///etc/passwd",
            "ftp://example.com", "https://user:pass@example.com/", "not-a-url",
            "https://", ""})
    void invalidUrls(String url) {
        assertThatThrownBy(() -> urls.validateAndNormalize(url))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void normalizationLowercasesSchemeAndHost() {
        assertThat(urls.validateAndNormalize("HTTPS://Example.COM/Path"))
                .isEqualTo("https://example.com/Path");
    }

    @ParameterizedTest
    @ValueSource(strings = {"my-link", "abc123", "a_b-c9"})
    void validAliases(String alias) {
        assertThat(aliases.validate(alias)).isEqualTo(alias);
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab", "has space", "api", "Actuator", "health",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "dot.name", ""})
    void invalidAliases(String alias) {
        assertThatThrownBy(() -> aliases.validate(alias))
                .isInstanceOf(ApiException.class);
    }
}
