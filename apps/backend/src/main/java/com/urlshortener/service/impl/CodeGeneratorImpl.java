package com.urlshortener.service.impl;

import com.urlshortener.service.*;

import org.springframework.stereotype.Component;

/**
 * Short-code generation: sequence -> Feistel scramble -> Base62, fixed 7 chars.
 * Unique by construction, non-sequential/non-enumerable, O(1).
 * Design: docs/design/html/algorithms.html
 */
@Component
public class CodeGeneratorImpl implements CodeGenerator  {
    static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    static final int LENGTH = 7;
    static final long SPACE = 3_521_614_606_208L; // 62^7
    private static final long MASK21 = (1L << 21) - 1;
    private static final long[] ROUND_KEYS = {0x9E3779B1L, 0x85EBCA6BL, 0xC2B2AE35L, 0x27D4EB2FL};

    public String encode(long sequenceValue) {
        if (sequenceValue < 0) throw new IllegalArgumentException("sequence value must be >= 0");
        long scrambled = scramble(sequenceValue % SPACE);
        char[] out = new char[LENGTH];
        long v = scrambled;
        for (int i = LENGTH - 1; i >= 0; i--) {
            out[i] = ALPHABET.charAt((int) (v % 62));
            v /= 62;
        }
        return new String(out);
    }

    /** Feistel permutation over 42 bits with cycle-walking into [0, 62^7). */
    long scramble(long value) {
        long x = value;
        do {
            x = feistel(x);
        } while (x >= SPACE);
        return x;
    }

    private long feistel(long x) {
        long left = (x >> 21) & MASK21;
        long right = x & MASK21;
        for (long key : ROUND_KEYS) {
            long f = ((right * 0x9E3779B97F4A7C15L) >>> 43) ^ key;
            long next = (left ^ (f & MASK21)) & MASK21;
            left = right;
            right = next;
        }
        return (left << 21) | right;
    }
}
