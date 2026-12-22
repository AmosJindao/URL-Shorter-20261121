package com.urlshortener.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ImportLinkTest {
    @Autowired MockMvc mvc;
    private static final String KEY = "test-bootstrap-key-123456";

    @Test
    void mixedRowsReportPerRowResults() throws Exception {
        String body = "{\"links\":["
                + "{\"destinationUrl\":\"https://example.com/1\",\"alias\":\"imp-1\"},"
                + "{\"destinationUrl\":\"javascript:alert(1)\"},"
                + "{\"destinationUrl\":\"https://example.com/2\",\"alias\":\"imp-2\"}]}";
        mvc.perform(post("/api/v1/links/import").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON)).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].created").value(true))
                .andExpect(jsonPath("$.results[1].created").value(false))
                .andExpect(jsonPath("$.results[2].created").value(true));
    }

    @Test
    void emptyBatchIs400() throws Exception {
        mvc.perform(post("/api/v1/links/import").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"links\":[]}"))
                .andExpect(status().isBadRequest());
    }
}
