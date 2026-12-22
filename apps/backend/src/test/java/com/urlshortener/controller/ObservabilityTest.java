package com.urlshortener.controller;

import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ObservabilityTest {
    @Autowired MockMvc mvc;
    @Autowired MeterRegistry meters;
    private static final String KEY = "test-bootstrap-key-123456";

    @Test
    void redirectMetricsRecordedAndPrometheusExposed() throws Exception {
        mvc.perform(post("/api/v1/links").header("X-Api-Key", KEY)
                        .contentType(java.util.Objects.requireNonNull(MediaType.APPLICATION_JSON))
                        .content("{\"destinationUrl\":\"https://example.com/obs\",\"alias\":\"obs-1\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/obs-1")).andExpect(status().isFound());
        assertThat(meters.counter("redirect.success").count()).isGreaterThanOrEqualTo(1);
        assertThat(meters.find("redirect.cache").counters()).isNotEmpty();
        mvc.perform(get("/actuator/prometheus").header("X-Api-Key", KEY))
                .andExpect(status().isOk());
    }
}
