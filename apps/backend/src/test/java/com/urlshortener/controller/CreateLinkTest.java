package com.urlshortener.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CreateLinkTest {
    @Autowired MockMvc mvc;
    private static final String KEY = "test-bootstrap-key-123456";

    @Test
    void createGeneratedCode() throws Exception {
        mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"https://example.com/a\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.code").isString())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createAliasThenDuplicateConflicts() throws Exception {
        String body = "{\"destinationUrl\":\"https://example.com/b\",\"alias\":\"my-alias-1\"}";
        mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON)).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("my-alias-1"));
        mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON)).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidUrlAndReservedAliasAre400() throws Exception {
        mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"https://example.com\",\"alias\":\"api\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unauthenticatedIs401() throws Exception {
        mvc.perform(post("/api/v1/links").contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"https://example.com\"}"))
                .andExpect(status().isUnauthorized());
    }
}
