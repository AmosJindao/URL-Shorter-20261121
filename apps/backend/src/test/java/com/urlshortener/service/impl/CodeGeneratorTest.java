package com.urlshortener.service.impl;

import com.urlshortener.service.*;


import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

class CodeGeneratorTest {
    private final CodeGenerator generator = new CodeGeneratorImpl();

    @Test
    void fixedLengthAndCharset() {
        for (long i = 0; i < 1000; i++) {
            String code = generator.encode(i);
            assertThat(code).hasSize(7).matches("[0-9A-Za-z]{7}");
        }
    }

    @Test
    void uniqueOverOneMillionAndNonSequential() {
        var seen = new HashSet<String>();
        for (long i = 0; i < 1_000_000; i++) {
            String code = generator.encode(i);
            assertThat(seen.add(code)).as("duplicate at %d", i).isTrue();
        }
        // Non-enumerable: consecutive sequence values must not produce
        // consecutive-looking codes (numeric Base62 neighbours).
        for (long i = 0; i < 1000; i++) {
            assertThat(generator.encode(i + 1)).isNotEqualTo(nextCode(generator.encode(i)));
        }
    }

    private String nextCode(String code) {
        String alphabet = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        char[] chars = code.toCharArray();
        for (int i = chars.length - 1; i >= 0; i--) {
            int idx = alphabet.indexOf(chars[i]);
            if (idx < 61) { chars[i] = alphabet.charAt(idx + 1); break; }
            chars[i] = alphabet.charAt(0);
        }
        return new String(chars);
    }

    @Test
    void deterministic() {
        assertThat(generator.encode(42)).isEqualTo(generator.encode(42));
        assertThat(generator.encode(42)).isNotEqualTo(generator.encode(43));
    }
}
