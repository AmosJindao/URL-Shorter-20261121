package com.urlshortener.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ErrorHandlerTest {
    @Autowired MockMvc mvc;

    @Test
    void traceIdHeaderPresentAndEchoed() throws Exception {
        mvc.perform(get("/actuator/health").header("X-Trace-Id", "trace-abc-123"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Trace-Id", "trace-abc-123"));
    }
}
