package com.urlshortener.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IdempotencyTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    private static final String KEY = "test-bootstrap-key-123456";

    @Test
    void sameKeySameBodyReplaysSameLink() throws Exception {
        String body = "{\"destinationUrl\":\"https://example.com/idem\"}";
        String first = mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .header("Idempotency-Key", "idem-test-1")
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON)).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String second = mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .header("Idempotency-Key", "idem-test-1")
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON)).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        assertThat(mapper.readTree(second).get("id").asText())
                .isEqualTo(mapper.readTree(first).get("id").asText());
    }

    @Test
    void sameKeyDifferentBodyConflicts() throws Exception {
        mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .header("Idempotency-Key", "idem-test-2")
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"https://example.com/one\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .header("Idempotency-Key", "idem-test-2")
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"https://example.com/two\"}"))
                .andExpect(status().isConflict());
    }
}
