package org.espm.validarlgpd;

import org.espm.validarlgpd.domain.RiskDecisionRequest;
import org.espm.validarlgpd.repository.RiskDecisionRepository;
import org.espm.validarlgpd.service.LgpdComplianceService;
import org.espm.validarlgpd.service.LgpdInventoryService;
import org.espm.validarlgpd.service.LgpdSchemaContractService;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class LgpdSecurityContextTest {
    private final LgpdComplianceService service = new LgpdComplianceService(
            new LgpdInventoryService(new ObjectMapper()),
            new LgpdSchemaContractService(new ObjectMapper()),
            mock(RiskDecisionRepository.class));

    @Test
    void missingTenantClaimIsRejected() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none")
                .claim("sub", "user-a")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).build();

        assertThrows(RuntimeException.class, () -> service.evaluate(jwt));
    }

    @Test
    void missingSubjectClaimIsRejectedForRiskDecision() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none")
                .claim("tenant_id", "tenant-a")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).build();

        var request = new RiskDecisionRequest("customer", "document", "justification", "SUI-123", null, "MIG-1");
        assertThrows(RuntimeException.class, () -> service.acceptRisk(request, jwt));
    }
}
