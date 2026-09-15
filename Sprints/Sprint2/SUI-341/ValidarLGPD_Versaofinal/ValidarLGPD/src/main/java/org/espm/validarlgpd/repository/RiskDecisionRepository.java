package org.espm.validarlgpd.repository;

import org.espm.validarlgpd.domain.DecisionStatus;
import org.espm.validarlgpd.domain.RiskDecision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RiskDecisionRepository extends JpaRepository<RiskDecision, Long> {
    Optional<RiskDecision> findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
            String tenantId, String tableName, String fieldName, String inventoryVersion, DecisionStatus status);

    Optional<RiskDecision> findByIdAndTenantId(Long id, String tenantId);
}

