package org.espm.implementaralertas.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveRejeitarAvaliacaoSemJwt() throws Exception {
        mockMvc.perform(post("/api/finops/alerts/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"period\":\"2026-09\",\"currentSpend\":\"100\",\"budgetLimit\":\"1000\",\"currency\":\"USD\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRejeitarDadosFinanceirosIncoerentes() throws Exception {
        mockMvc.perform(post("/api/finops/alerts/evaluate")
                        .with(jwt().jwt(jwt -> jwt.claim("tenant_id", "tenant-42")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"period\":\"2026-09\",\"currentSpend\":\"-100\",\"budgetLimit\":\"1000\",\"currency\":\"USD\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveAceitarJwtComTenantEEntrarNoEndpointProtegido() throws Exception {
        mockMvc.perform(post("/api/finops/alerts/evaluate")
                        .with(jwt().jwt(jwt -> jwt.claim("tenant_id", "tenant-42")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"period\":\"2026-09\",\"currentSpend\":\"100\",\"budgetLimit\":\"1000\",\"currency\":\"USD\"}"))
                .andExpect(status().isOk());
    }
}
