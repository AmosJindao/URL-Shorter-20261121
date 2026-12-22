package com.urlshortener.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UpdateDeleteLinkTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    private static final String KEY = "test-bootstrap-key-123456";

    private String create(String alias, String dest) throws Exception {
        String body = mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"" + dest + "\",\"alias\":\"" + alias + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("id").asText();
    }

    @Test
    void editTakesEffectOnNextRedirect() throws Exception {
        String id = create("edit-1", "https://example.com/old");
        mvc.perform(get("/edit-1")).andExpect(header().string("Location", "https://example.com/old"));
        mvc.perform(patch("/api/v1/links/" + id).header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"https://example.com/new\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/edit-1")).andExpect(header().string("Location", "https://example.com/new"));
    }

    @Test
    void disableAndDeleteReturn410() throws Exception {
        String id = create("gone-1", "https://example.com/gone");
        mvc.perform(patch("/api/v1/links/" + id).header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"disabled\":true}"))
                .andExpect(status().isOk());
        mvc.perform(get("/gone-1")).andExpect(status().isGone());

        String id2 = create("gone-2", "https://example.com/gone2");
        mvc.perform(delete("/api/v1/links/" + id2).header("X-Api-Key", KEY))
                .andExpect(status().isNoContent());
        mvc.perform(get("/gone-2")).andExpect(status().isGone());
        mvc.perform(get("/api/v1/links/" + id2).header("X-Api-Key", KEY))
                .andExpect(status().isNotFound());
    }

    @Test
    void staleVersionConflicts() throws Exception {
        String id = create("ver-1", "https://example.com/ver");
        mvc.perform(patch("/api/v1/links/" + id).header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"title\":\"x\",\"version\":99}"))
                .andExpect(status().isConflict());
    }
}
