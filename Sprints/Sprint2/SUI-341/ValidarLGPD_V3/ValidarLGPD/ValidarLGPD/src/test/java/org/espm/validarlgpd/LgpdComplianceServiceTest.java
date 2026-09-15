package org.espm.validarlgpd;

import org.espm.validarlgpd.domain.RiskDecisionRequest;
import org.espm.validarlgpd.repository.RiskDecisionRepository;
import org.espm.validarlgpd.service.LgpdComplianceService;
import org.espm.validarlgpd.service.LgpdInventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LgpdComplianceServiceTest {
    private final RiskDecisionRepository repo = mock(RiskDecisionRepository.class);
    private final LgpdComplianceService service = new LgpdComplianceService(new LgpdInventoryService(new ObjectMapper()), repo);

    private Jwt jwt(String tenant, String user, String... roles) {
        return Jwt.withTokenValue("t").header("alg", "none")
                .claim("sub", user).claim("tenant_id", tenant).claim("roles", java.util.Arrays.asList(roles))
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300)).build();
    }

    @Test
    void shouldEvaluateEntireInventoryWithoutClientFieldSelection() {
        when(repo.findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                any(), any(), any(), any())).thenReturn(Optional.empty());

        var result = service.evaluate(jwt("tenant-a", "user-a", "ADMIN"));

        assertEquals(3, result.totalFieldsAnalyzed());
        assertTrue(result.conformities().stream().anyMatch(x -> x.contains("customer.email")));
        assertTrue(result.pendingRisks().stream().anyMatch(x -> x.contains("customer.document")));
        verify(repo, times(3)).findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(any(), any(), any(), any());
    }

    @Test
    void shouldRespectTenantWhenReadingActiveDecision() {
        when(repo.findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                eq("tenant-a"), any(), any(), any())).thenReturn(Optional.empty());

        service.evaluate(jwt("tenant-a", "user-a"));

        verify(repo).findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                eq("tenant-a"), any(), any(), any());
        verify(repo, never()).findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                eq("tenant-b"), any(), any(), any());
    }

    @Test
    void shouldRejectRiskAcceptanceWithWrongMigration() {
        var request = new RiskDecisionRequest("customer", "document",
                "Justificativa", "SUI-123", null, "WRONG-MIGRATION");

        assertThrows(IllegalArgumentException.class,
                () -> service.acceptRisk(request, jwt("tenant-a", "user-a", "DPO")));
        verify(repo, never()).save(any());
    }

    @Test
    void shouldUseRealJwtSubjectAsDecisionAuthor() {
        when(repo.findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                any(), any(), any(), any())).thenReturn(Optional.empty());

        var saved = org.espm.validarlgpd.domain.RiskDecision.active(
                "tenant-a", "customer", "document", "v1", "NOT_PROVIDED_IN_SOURCE_ZIP",
                "user-from-jwt", "justification", "SUI-123", null, Instant.now());
        when(repo.save(any())).thenReturn(saved);

        var request = new RiskDecisionRequest("customer", "document",
                "Justificativa", "SUI-123", null, "NOT_PROVIDED_IN_SOURCE_ZIP");

        var decision = service.acceptRisk(request, jwt("tenant-a", "user-from-jwt", "DPO"));

        assertEquals("user-from-jwt", decision.getResponsibleUser());
        assertEquals("tenant-a", decision.getTenantId());
    }

    @Test
    void shouldNotAllowRevocationAcrossTenants() {
        var decision = org.espm.validarlgpd.domain.RiskDecision.active(
                "tenant-b", "customer", "document", "v1", "NOT_PROVIDED_IN_SOURCE_ZIP",
                "user-b", "justification", "SUI-123", null, Instant.now());
        when(repo.findById(10L)).thenReturn(Optional.of(decision));

        assertThrows(IllegalArgumentException.class,
                () -> service.revokeRisk(10L, jwt("tenant-a", "user-a", "ADMIN")));
        verify(repo, never()).save(any());
    }
}
