package com.urlshortener.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PreviewLinkTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    private static final String KEY = "test-bootstrap-key-123456";

    @Test
    void ownerPreviewShowsDestination() throws Exception {
        String body = mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"https://example.com/prev\",\"alias\":\"prev-1\",\"title\":\"Prev\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = mapper.readTree(body).get("id").asText();
        mvc.perform(get("/api/v1/links/" + id + "/preview").header("X-Api-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destinationUrl").value("https://example.com/prev"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        // not public: no key -> 401 (boundary pinned)
        mvc.perform(get("/api/v1/links/" + id + "/preview"))
                .andExpect(status().isUnauthorized());
    }
}
