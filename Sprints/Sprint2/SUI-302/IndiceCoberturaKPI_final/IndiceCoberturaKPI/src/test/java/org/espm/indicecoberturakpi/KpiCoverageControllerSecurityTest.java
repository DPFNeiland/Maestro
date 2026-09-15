package org.espm.indicecoberturakpi;

import org.espm.indicecoberturakpi.controller.KpiCoverageController;
import org.espm.indicecoberturakpi.domain.CoverageStatus;
import org.espm.indicecoberturakpi.domain.KpiCoverageResult;
import org.espm.indicecoberturakpi.domain.KpiInput;
import org.espm.indicecoberturakpi.service.KpiCoverageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = KpiCoverageController.class)
@Import({org.espm.indicecoberturakpi.security.SecurityConfig.class,
        org.espm.indicecoberturakpi.error.ApiExceptionHandler.class})
class KpiCoverageControllerSecurityTest {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    KpiCoverageService service;

    @Test
    void shouldRejectAnonymousRequest() throws Exception {
        mvc.perform(post("/api/kpi/coverage/evaluate")
                        .contentType("application/json")
                        .content("{\"kpiName\":\"ROI\",\"period\":\"2026-09\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectTokenWithoutScope() throws Exception {
        mvc.perform(post("/api/kpi/coverage/evaluate")
                        .with(jwt().jwt(jwt -> jwt.claim("tenant_id", "tenant-a")))
                        .contentType("application/json")
                        .content("{\"kpiName\":\"ROI\",\"period\":\"2026-09\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectMissingTenantClaim() throws Exception {
        mvc.perform(post("/api/kpi/coverage/evaluate")
                        .with(jwt().authorities(() -> "SCOPE_kpi:read"))
                        .contentType("application/json")
                        .content("{\"kpiName\":\"ROI\",\"period\":\"2026-09\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldUseTenantFromJwt() throws Exception {
        KpiCoverageResult result = new KpiCoverageResult(
                "tenant-a", "ROI", "2026-09", "%", BigDecimal.ONE, new BigDecimal("100.00"),
                "HIGH", CoverageStatus.AVAILABLE, true, 100, 100,
                Instant.parse("2026-09-14T12:00:00Z"), Instant.parse("2026-09-14T12:00:00Z"),
                "source", "rule", "bands");
        when(service.evaluateCoverage(org.mockito.ArgumentMatchers.any(org.espm.indicecoberturakpi.security.AuthenticatedTenant.class), any(KpiInput.class))).thenReturn(result);

        mvc.perform(post("/api/kpi/coverage/evaluate")
                        .with(jwt().authorities(() -> "SCOPE_kpi:read")
                                .jwt(jwt -> jwt.claim("tenant_id", "tenant-a")))
                        .contentType("application/json")
                        .content("{\"kpiName\":\"ROI\",\"period\":\"2026-09\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantId").value("tenant-a"));
    }
}
