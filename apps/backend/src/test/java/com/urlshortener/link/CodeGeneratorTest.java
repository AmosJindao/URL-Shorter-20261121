package com.urlshortener.link;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

class CodeGeneratorTest {
    private final CodeGenerator generator = new CodeGenerator();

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
        String previous = null;
        int sequentialNeighbours = 0;
        for (long i = 0; i < 1_000_000; i++) {
            String code = generator.encode(i);
            assertThat(seen.add(code)).as("duplicate at %d", i).isTrue();
            if (previous != null && code.compareTo(previous) == 1) sequentialNeighbours++;
            previous = code;
        }
        assertThat(sequentialNeighbours).isLessThan(10);
    }

    @Test
    void deterministic() {
        assertThat(generator.encode(42)).isEqualTo(generator.encode(42));
        assertThat(generator.encode(42)).isNotEqualTo(generator.encode(43));
    }
}
