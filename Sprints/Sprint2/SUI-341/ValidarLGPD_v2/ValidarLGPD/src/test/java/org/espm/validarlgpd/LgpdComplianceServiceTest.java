package org.espm.validarlgpd;

import org.espm.validarlgpd.domain.PersonalDataRecord;
import org.espm.validarlgpd.repository.RiskDecisionRepository;
import org.espm.validarlgpd.service.LgpdComplianceService;
import org.espm.validarlgpd.service.LgpdInventoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class LgpdComplianceServiceTest {
    private final RiskDecisionRepository repo = mock(RiskDecisionRepository.class);
    private final LgpdComplianceService service = new LgpdComplianceService(new LgpdInventoryService(new ObjectMapper()), repo);

    private Jwt jwt(String tenant, String user) {
        return Jwt.withTokenValue("t").header("alg", "none").claim("sub", user).claim("tenant_id", tenant)
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).build();
    }

    @Test
    void shouldPassForFullyCompliantField() {
        var result = service.evaluate(List.of(new PersonalDataRecord("customer", "email", null, null, null, null, false)), jwt("tenant-a", "user-a"));
        assertEquals("CONFORME", result.status().name());
        assertTrue(result.compliant());
    }

    @Test
    void shouldReportUnknownFieldAsNonCompliant() {
        var result = service.evaluate(List.of(new PersonalDataRecord("customer", "secret", null, null, null, null, false)), jwt("tenant-a", "user-a"));
        assertEquals("NAO_CONFORME", result.status().name());
        assertFalse(result.violations().isEmpty());
    }

    @Test
    void shouldKeepRiskPendingWithoutFormalAcceptance() {
        var result = service.evaluate(List.of(new PersonalDataRecord("customer", "document", null, null, null, null, false)), jwt("tenant-a", "user-a"));
        assertEquals("PENDENTE_DE_ACEITE", result.status().name());
        assertEquals(1, result.pendingRisks().size());
    }
}
