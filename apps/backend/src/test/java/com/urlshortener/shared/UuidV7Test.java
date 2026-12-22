package com.urlshortener.shared;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

class UuidV7Test {
    @Test
    void versionVariantAndUniqueness() {
        var seen = new HashSet<>();
        for (int i = 0; i < 10_000; i++) {
            var id = UuidV7.generate();
            assertThat(id.version()).isEqualTo(7);
            assertThat(id.variant()).isEqualTo(2);
            assertThat(seen.add(id)).isTrue();
        }
    }
}
