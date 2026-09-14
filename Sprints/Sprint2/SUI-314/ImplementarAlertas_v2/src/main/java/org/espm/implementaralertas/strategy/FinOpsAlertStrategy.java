package org.espm.implementaralertas.strategy;

import org.espm.implementaralertas.domain.TenantFinOpsContext;

import java.util.Optional;

public interface FinOpsAlertStrategy {

    Optional<AlertCandidate> evaluate(TenantFinOpsContext context);
}
