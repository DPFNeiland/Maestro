package org.espm.implementaralertas.strategy;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.TenantFinOpsContext;

import java.util.Optional;

public interface FinOpsAlertStrategy {

    Optional<Alert> evaluate(TenantFinOpsContext context);

    Alert.AlertCategory getCategory();
}