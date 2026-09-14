package org.espm.implementaralertas.strategy;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class MissingInvoiceStrategy implements FinOpsAlertStrategy {

    @Override
    public Optional<Alert> evaluate(TenantFinOpsContext context) {
        if (context.isInvoiceMissing()) {
            return Optional.of(Alert.createOpenAlert(
                    context.tenantId(),
                    context.period(),
                    getCategory(),
                    Alert.Severity.HIGH,
                    "Fatura esperada está ausente ou inconsistente para o período. O custo não foi zerado automaticamente."
            ));
        }

        return Optional.empty();
    }

    @Override
    public Alert.AlertCategory getCategory() {
        return Alert.AlertCategory.MISSING_INVOICE;
    }
}