package com.urlshortener.controller;

import com.urlshortener.service.ApiKeyService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiKeyAuthTest {
    @Autowired MockMvc mvc;
    @Autowired ApiKeyService apiKeyService;

    @Test
    void missingKeyIs401ProblemJson() throws Exception {
        mvc.perform(get("/api/v1/links"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void invalidKeyIs401() throws Exception {
        mvc.perform(get("/api/v1/links").header("X-Api-Key", "wrong-key"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void bootstrapKeyAuthenticatesAndRevocationWorks() {
        var id = apiKeyService.authenticate("test-bootstrap-key-123456");
        org.assertj.core.api.Assertions.assertThat(id).isPresent();
        var second = apiKeyService.createIfAbsent("second-test-key-abcdef", "test");
        org.assertj.core.api.Assertions.assertThat(
                apiKeyService.authenticate("second-test-key-abcdef")).isPresent();
        apiKeyService.revoke(second.getId());
        org.assertj.core.api.Assertions.assertThat(
                apiKeyService.authenticate("second-test-key-abcdef")).isEmpty();
    }

    @Test
    void actuatorMetricsRequiresKey() throws Exception {
        mvc.perform(get("/actuator/metrics")).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/metrics").header("X-Api-Key", "test-bootstrap-key-123456"))
                .andExpect(status().isOk());
    }
}
