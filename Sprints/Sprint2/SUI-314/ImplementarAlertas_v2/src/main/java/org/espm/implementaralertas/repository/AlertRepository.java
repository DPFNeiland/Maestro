package org.espm.implementaralertas.repository;

import org.espm.implementaralertas.domain.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlertRepository extends JpaRepository<Alert, UUID> {

    Optional<Alert> findByTenantIdAndDeduplicationKey(String tenantId, String deduplicationKey);

    List<Alert> findByTenantIdOrderByCreatedAtDesc(String tenantId);

    List<Alert> findByTenantIdAndPeriodOrderByCreatedAtDesc(String tenantId, String period);
}
