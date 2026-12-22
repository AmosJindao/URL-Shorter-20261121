package com.urlshortener.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RedirectTest {
    @Autowired MockMvc mvc;
    private static final String KEY = "test-bootstrap-key-123456";

    @Test
    void redirect302WithCacheControl() throws Exception {
        mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"https://example.com/target\",\"alias\":\"redir-1\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/redir-1"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://example.com/target"))
                .andExpect(header().string("Cache-Control", "no-cache, private"));
    }

    @Test
    void unknownCode404() throws Exception {
        mvc.perform(get("/no-such-code-xyz")).andExpect(status().isNotFound());
        // second hit exercises the negative cache
        mvc.perform(get("/no-such-code-xyz")).andExpect(status().isNotFound());
    }
}
