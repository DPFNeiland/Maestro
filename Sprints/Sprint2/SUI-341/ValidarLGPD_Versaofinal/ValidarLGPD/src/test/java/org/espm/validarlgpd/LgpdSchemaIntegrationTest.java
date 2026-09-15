package org.espm.validarlgpd;

import org.espm.validarlgpd.repository.RiskDecisionRepository;
import org.espm.validarlgpd.service.LgpdComplianceService;
import org.espm.validarlgpd.service.LgpdInventoryService;
import org.espm.validarlgpd.service.LgpdSchemaContractService;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LgpdSchemaIntegrationTest {
    @Test
    void schemaContractMustParticipateInComplianceEvaluation() {
        var inventory = new LgpdInventoryService(new ObjectMapper());
        var schema = mock(LgpdSchemaContractService.class);
        when(schema.hasAuthoritativeSource()).thenReturn(true);
        when(schema.matches(any())).thenReturn(false);
        when(schema.fields()).thenReturn(Set.of("customer.email"));

        var repo = mock(RiskDecisionRepository.class);
        when(repo.findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                any(), any(), any(), any(), any())).thenReturn(java.util.Optional.empty());

        var service = new LgpdComplianceService(inventory, schema, repo);
        var jwt = Jwt.withTokenValue("t").header("alg", "none")
                .claim("sub", "user-a").claim("tenant_id", "tenant-a")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).build();

        var result = service.evaluate(jwt);
        assertTrue(result.violations().stream().anyMatch(v -> v.contains("Inventário divergente do schema real")));
        verify(schema).matches(any());
    }
}
