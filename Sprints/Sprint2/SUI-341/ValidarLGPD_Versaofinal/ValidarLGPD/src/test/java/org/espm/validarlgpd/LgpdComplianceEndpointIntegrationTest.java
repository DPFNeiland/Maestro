package org.espm.validarlgpd;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
class LgpdComplianceEndpointIntegrationTest {
    @Autowired
    MockMvc mockMvc;

    @Test
    void shouldEvaluateComplianceThroughProtectedEndpointUsingAuthenticatedTenant() throws Exception {
        mockMvc.perform(get("/api/lgpd/validate")
                        .with(jwt().jwt(j -> j.claim("tenant_id", "tenant-a")
                                .claim("sub", "user-a"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_DPO"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inventoryVersion").value("v1"))
                .andExpect(jsonPath("$.inventorySha256").isString())
                .andExpect(jsonPath("$.schemaSha256").isString())
                .andExpect(jsonPath("$.totalFieldsAnalyzed").value(3));
    }

    @Test
    void shouldRejectWithoutComplianceRole() throws Exception {
        mockMvc.perform(get("/api/lgpd/validate")
                        .with(jwt().jwt(j -> j.claim("tenant_id", "tenant-a")
                                .claim("sub", "user-a"))
                                .authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }
}
