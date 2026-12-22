package com.urlshortener.shared;

import java.security.SecureRandom;
import java.util.UUID;

/** Time-ordered UUIDv7 generation (RFC 9562). */
public final class UuidV7 {
    private static final SecureRandom RANDOM = new SecureRandom();

    private UuidV7() {
    }

    public static UUID generate() {
        long ms = System.currentTimeMillis();
        long randA = RANDOM.nextInt(0x1000);
        long msb = (ms << 16) | (0x7L << 12) | randA;
        long lsb = (0b10L << 62) | (RANDOM.nextLong() & 0x3FFF_FFFF_FFFF_FFFFL);
        return new UUID(msb, lsb);
    }
}
