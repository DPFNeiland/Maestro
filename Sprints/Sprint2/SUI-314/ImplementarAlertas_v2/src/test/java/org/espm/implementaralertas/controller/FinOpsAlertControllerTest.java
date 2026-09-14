package org.espm.implementaralertas.controller;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.dto.AlertEvaluationRequest;
import org.espm.implementaralertas.security.JwtTenantService;
import org.espm.implementaralertas.service.FinOpsAlertService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinOpsAlertControllerTest {

    @Test
    void deveUsarTenantDoJwt() {
        FinOpsAlertService service = Mockito.mock(FinOpsAlertService.class);
        JwtTenantService tenantService = new JwtTenantService();
        FinOpsAlertController controller = new FinOpsAlertController(service, tenantService);
        AlertEvaluationRequest request = new AlertEvaluationRequest(
                "2026-09", BigDecimal.ZERO, new BigDecimal("10000"), "USD", LocalDate.now().plusDays(30), null
        );

        Jwt jwt = new Jwt(
                "token",
                Instant.now(), Instant.now().plusSeconds(300),
                Map.of("alg", "HS256"),
                Map.of("sub", "user-1", "tenant_id", "tenant-42")
        );
        JwtAuthenticationToken authentication = new JwtAuthenticationToken(jwt);

        controller.evaluateAlerts(request, authentication);

        Mockito.verify(service).evaluateAll(request, "tenant-42");
        assertEquals("tenant-42", tenantService.currentTenantId(authentication));
    }
}
