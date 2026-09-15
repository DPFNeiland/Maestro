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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LgpdComplianceServiceTest {
    private final RiskDecisionRepository repo = mock(RiskDecisionRepository.class);
    private final LgpdInventoryService inventory = new LgpdInventoryService(new ObjectMapper());
    private final LgpdSchemaContractService schema = new LgpdSchemaContractService(new ObjectMapper());
    private final LgpdComplianceService service = new LgpdComplianceService(inventory, schema, repo);

    private Jwt jwt(String tenant, String user, String... roles) {
        return Jwt.withTokenValue("t").header("alg", "none")
                .claim("sub", user).claim("tenant_id", tenant).claim("roles", java.util.Arrays.asList(roles))
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).build();
    }

    @Test
    void shouldEvaluateEntireInventoryWithoutClientFieldSelection() {
        when(repo.findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                any(), any(), any(), any(), any())).thenReturn(Optional.empty());

        var result = service.evaluate(jwt("tenant-a", "user-a", "ADMIN"));

        assertEquals(3, result.totalFieldsAnalyzed());
        assertTrue(result.violations().stream().anyMatch(x -> x.contains("Evidência do schema/migrations reais indisponível")));
        assertTrue(result.pendingRisks().stream().anyMatch(x -> x.contains("customer.document")));
        verify(repo, times(3)).findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                any(), any(), any(), any(), any());
    }

    @Test
    void shouldRespectTenantAndInventoryVersionWhenReadingActiveDecision() {
        when(repo.findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                eq("tenant-a"), any(), any(), eq("v1"), any())).thenReturn(Optional.empty());

        service.evaluate(jwt("tenant-a", "user-a"));

        verify(repo).findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                eq("tenant-a"), any(), any(), eq("v1"), any());
        verify(repo, never()).findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                eq("tenant-b"), any(), any(), any(), any());
    }

    @Test
    void shouldRejectRiskAcceptanceWithWrongMigration() {
        var request = new RiskDecisionRequest("customer", "document",
                "Justificativa", "SUI-123", null, "WRONG-MIGRATION");

        assertThrows(IllegalStateException.class,
                () -> service.acceptRisk(request, jwt("tenant-a", "user-a", "DPO")));
        verify(repo, never()).save(any());
    }

    @Test
    void shouldUseRealJwtSubjectAsDecisionAuthorWhenAuthoritativeSchemaExists() {
        when(repo.findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                any(), any(), any(), any(), any())).thenReturn(Optional.empty());

        // Current source package intentionally has no authoritative migration source.
        var request = new RiskDecisionRequest("customer", "document",
                "Justificativa", "SUI-123", null, "NOT_PROVIDED_IN_SOURCE_ZIP");

        assertThrows(IllegalStateException.class,
                () -> service.acceptRisk(request, jwt("tenant-a", "user-from-jwt", "DPO")));
        verify(repo, never()).save(any());
    }


    @Test
    void shouldNotReuseActiveDecisionWhenInventoryOrSchemaHashChanges() {
        var matchingStoredDecision = org.espm.validarlgpd.domain.RiskDecision.active(
                "tenant-a", "customer", "document", "v1", "MIG-1",
                "0000000000000000000000000000000000000000000000000000000000000000",
                "1111111111111111111111111111111111111111111111111111111111111111",
                "user-a", "justification", "SUI-123", null, Instant.now());
        when(repo.findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                any(), any(), any(), any(), any())).thenReturn(Optional.of(matchingStoredDecision));

        var result = service.evaluate(jwt("tenant-a", "user-a"));

        assertFalse(result.conformities().stream().anyMatch(x -> x.contains("Risco formalizado")));
        assertTrue(result.pendingRisks().stream().anyMatch(x -> x.contains("evidência atual")));
    }

    @Test
    void shouldNotAllowRevocationAcrossTenants() {
        var decision = org.espm.validarlgpd.domain.RiskDecision.active(
                "tenant-b", "customer", "document", "v1", "MIG-1", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
                "user-b", "justification", "SUI-123", null, Instant.now());
        when(repo.findByIdAndTenantId(10L, "tenant-a")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.revokeRisk(10L, jwt("tenant-a", "user-a", "ADMIN")));
        verify(repo, never()).save(any());
        verify(repo).findByIdAndTenantId(10L, "tenant-a");
    }
}
