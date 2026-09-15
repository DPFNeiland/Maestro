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
                "NOT_PROVIDED_IN_SOURCE_ZIP", "user-a",
                "justification", "SUI-123", "ADR-1", Instant.now()));

        assertTrue(repository.findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                "tenant-a", "customer", "document", DecisionStatus.ACTIVE).isPresent());

        assertTrue(repository.findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                "tenant-b", "customer", "document", DecisionStatus.ACTIVE).isEmpty());
    }

    @Test
    void revokedDecisionMustNotBeReturnedAsActive() {
        var decision = repository.save(RiskDecision.active(
                "tenant-a", "customer", "document", "v1",
                "NOT_PROVIDED_IN_SOURCE_ZIP", "user-a",
                "justification", "SUI-123", null, Instant.now()));

        decision.revoke("user-a", Instant.now());

        assertTrue(repository.findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                "tenant-a", "customer", "document", DecisionStatus.ACTIVE).isEmpty());

        assertTrue(repository.findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                "tenant-a", "customer", "document", DecisionStatus.REVOKED).isPresent());
    }
}
