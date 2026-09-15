package org.espm.validarlgpd.repository;

import org.espm.validarlgpd.domain.DecisionStatus;
import org.espm.validarlgpd.domain.RiskDecision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RiskDecisionRepository extends JpaRepository<RiskDecision, Long> {
    Optional<RiskDecision> findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
            String tenantId, String tableName, String fieldName, DecisionStatus status);
}
