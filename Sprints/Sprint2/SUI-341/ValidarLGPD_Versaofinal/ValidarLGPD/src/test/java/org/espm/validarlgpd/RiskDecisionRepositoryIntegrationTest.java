package org.espm.validarlgpd;

import org.espm.validarlgpd.domain.DecisionStatus;
import org.espm.validarlgpd.domain.RiskDecision;
import org.espm.validarlgpd.repository.RiskDecisionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class RiskDecisionRepositoryIntegrationTest {
    @Autowired
    RiskDecisionRepository repository;

    @Test
    void shouldPersistAndLookupDecisionOnlyWithinTenant() {
        repository.save(RiskDecision.active(
                "tenant-a", "customer", "document", "v1",
                "V1__CUSTOMER.sql", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "user-a",
                "justification", "SUI-123", "ADR-1", Instant.now()));

        assertNotNull(repository.findById(1L).orElseThrow().getInventorySha256());
        assertEquals(64, repository.findById(1L).orElseThrow().getInventorySha256().length());
        assertNotNull(repository.findById(1L).orElseThrow().getSchemaSha256());

        assertTrue(repository.findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                "tenant-a", "customer", "document", "v1", DecisionStatus.ACTIVE).isPresent());

        assertTrue(repository.findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                "tenant-b", "customer", "document", "v1", DecisionStatus.ACTIVE).isEmpty());
    }

    @Test
    void shouldPreventTwoActiveDecisionsForSameTenantFieldAndInventoryVersion() {
        repository.saveAndFlush(RiskDecision.active(
                "tenant-a", "customer", "document", "v1",
                "V1__CUSTOMER.sql", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "user-a",
                "justification", "SUI-123", null, Instant.now()));

        assertThrows(Exception.class, () -> repository.saveAndFlush(RiskDecision.active(
                "tenant-a", "customer", "document", "v1",
                "V1__CUSTOMER.sql", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "user-b",
                "justification", "SUI-456", null, Instant.now())));
    }

    @Test
    void revokedDecisionMustAllowAnewActiveDecisionForSameVersion() {
        var first = repository.saveAndFlush(RiskDecision.active(
                "tenant-a", "customer", "document", "v1",
                "V1__CUSTOMER.sql", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "user-a",
                "justification", "SUI-123", null, Instant.now()));
        first.revoke("user-a", Instant.now());
        repository.saveAndFlush(first);

        var second = repository.saveAndFlush(RiskDecision.active(
                "tenant-a", "customer", "document", "v1",
                "V1__CUSTOMER.sql", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "user-b",
                "justification", "SUI-456", null, Instant.now()));

        assertNotNull(second.getId());
        assertEquals(DecisionStatus.ACTIVE, second.getStatus());
    }

    @Test
    void revokedDecisionMustNotBeReturnedAsActive() {
        var decision = repository.save(RiskDecision.active(
                "tenant-a", "customer", "document", "v1",
                "V1__CUSTOMER.sql", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "user-a",
                "justification", "SUI-123", null, Instant.now()));

        decision.revoke("user-a", Instant.now());

        assertTrue(repository.findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                "tenant-a", "customer", "document", "v1", DecisionStatus.ACTIVE).isEmpty());

        assertTrue(repository.findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                "tenant-a", "customer", "document", "v1", DecisionStatus.REVOKED).isPresent());
    }
}
