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
class StatsApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    private static final String KEY = "test-bootstrap-key-123456";

    @Test
    void statsAfterClicks() throws Exception {
        String body = mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"https://example.com/stats\",\"alias\":\"stats-1\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = mapper.readTree(body).get("id").asText();

        mvc.perform(get("/stats-1").header("Referer", "https://news.example.com/story")
                        .header("User-Agent", "Mozilla/5.0 Test"))
                .andExpect(status().isFound());
        // async click recording: poll briefly
        long total = 0;
        for (int i = 0; i < 20 && total == 0; i++) {
            Thread.sleep(100);
            String stats = mvc.perform(get("/api/v1/links/" + id + "/stats")
                            .header("X-Api-Key", KEY))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            total = mapper.readTree(stats).get("totalClicks").asLong();
        }
        org.assertj.core.api.Assertions.assertThat(total).isEqualTo(1);
        mvc.perform(get("/api/v1/links/" + id + "/stats").header("X-Api-Key", KEY))
                .andExpect(jsonPath("$.topReferrers['news.example.com']").value(1));
    }

    @Test
    void statsUnknownLink404() throws Exception {
        mvc.perform(get("/api/v1/links/00000000-0000-7000-8000-000000000000/stats")
                        .header("X-Api-Key", KEY))
                .andExpect(status().isNotFound());
    }
}
