package com.urlshortener.repository;

import com.urlshortener.entity.ClickEvent;

import com.urlshortener.shared.UuidV7;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ClickEventRepositoryTest {
    @Autowired ClickEventRepository clicks;

    @Test
    void saveAndCount() {
        UUID linkId = UuidV7.generate();
        clicks.save(new ClickEvent(UuidV7.generate(), linkId, Instant.now(),
                "example.com", "JUnit", "abc123", false));
        assertThat(clicks.countByLinkId(linkId)).isEqualTo(1);
    }
}
