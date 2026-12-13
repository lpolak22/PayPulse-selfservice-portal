package com.example.paypulse.api;

import com.example.paypulse.support.ApiIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@TestPropertySource(properties = "seed.maintenance.token=")
class SeedRefreshDisabledApiTest extends ApiIntegrationTest {

    @Test
    void endpointIsHiddenWhenNoTokenIsConfigured() throws Exception {
        mockMvc.perform(post("/api/maintenance/seed/refresh").header("X-Maintenance-Token", ""))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
