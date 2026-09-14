package org.espm.implementaralertas.strategy;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.BillingInfo;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class MissingInvoiceStrategy implements FinOpsAlertStrategy {

    @Override
    public Optional<AlertCandidate> evaluate(TenantFinOpsContext context) {
        BillingInfo billing = context.billing();
        if (billing == null || billing.expectedInvoiceDate() == null) {
            return Optional.empty();
        }

        LocalDate today = LocalDate.now();
        boolean missing = billing.lastInvoiceDate() == null
                && billing.expectedInvoiceDate().isBefore(today);

        if (!missing) {
            return Optional.empty();
        }

        String sourceReference = billing.sourceReference() == null || billing.sourceReference().isBlank()
                ? "invoice:" + context.period()
                : billing.sourceReference();

        Map<String, String> evidence = new LinkedHashMap<>();
        evidence.put("frequency", billing.frequency());
        evidence.put("expectedInvoiceDate", billing.expectedInvoiceDate().toString());
        evidence.put("lastInvoiceDate", billing.lastInvoiceDate() == null ? "" : billing.lastInvoiceDate().toString());
        evidence.put("currentDate", today.toString());
        evidence.put("costAssumption", "NOT_ZERO");

        return Optional.of(new AlertCandidate(
                Alert.AlertCategory.MISSING_INVOICE,
                Alert.Severity.HIGH,
                "A fatura esperada não foi identificada até a data prevista.",
                "Verificar a origem de faturamento e reconciliar a fatura antes de assumir qualquer custo.",
                context.currency(),
                sourceReference,
                evidence
        ));
    }
}
