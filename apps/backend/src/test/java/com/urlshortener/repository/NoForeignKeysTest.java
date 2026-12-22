package com.urlshortener.repository;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guard for the no-foreign-keys skill: migrations must never declare
 * REFERENCES / FOREIGN KEY constraints.
 */
class NoForeignKeysTest {

    @Test
    void migrationsDeclareNoForeignKeys() throws IOException {
        Path dir = Path.of("src/main/resources/db/migration");
        assertThat(Files.isDirectory(dir)).isTrue();
        List<Path> migrations;
        try (Stream<Path> stream = Files.list(dir)) {
            migrations = stream.filter(p -> p.toString().endsWith(".sql")).toList();
        }
        assertThat(migrations).isNotEmpty();
        for (Path migration : migrations) {
            String sql = Files.readString(migration).toLowerCase(Locale.ROOT);
            assertThat(sql)
                    .as("migration %s must not declare foreign keys", migration.getFileName())
                    .doesNotContain("references")
                    .doesNotContain("foreign key");
        }
    }
}
