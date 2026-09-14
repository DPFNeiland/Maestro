package org.espm.implementaralertas.strategy;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;

@Component
public class BudgetAlertStrategy implements FinOpsAlertStrategy {

    private final BigDecimal warningThreshold;

    public BudgetAlertStrategy(@Value("${finops.alerts.budget-warning-threshold:0.80}") BigDecimal warningThreshold) {
        this.warningThreshold = warningThreshold;
    }

    @Override
    public Optional<AlertCandidate> evaluate(TenantFinOpsContext context) {
        if (context.budgetLimit() == null || context.currentSpend() == null
                || context.budgetLimit().compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }

        BigDecimal usage = context.currentSpend().divide(context.budgetLimit(), 6, RoundingMode.HALF_UP);
        String currency = "USD";
        String reference = "budget:" + context.period();

        if (usage.compareTo(BigDecimal.ONE) >= 0) {
            return Optional.of(new AlertCandidate(
                    Alert.AlertCategory.BUDGET_EXCEEDED,
                    Alert.Severity.CRITICAL,
                    "O consumo atingiu ou excedeu o orçamento configurado.",
                    "Revisar consumo atual e adotar medidas de redução de custos.",
                    currency,
                    reference,
                    Map.of(
                            "budgetLimit", context.budgetLimit().toPlainString(),
                            "currentSpend", context.currentSpend().toPlainString(),
                            "usagePercentage", usage.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP).toPlainString()
                    )
            ));
        }

        if (usage.compareTo(warningThreshold) >= 0) {
            return Optional.of(new AlertCandidate(
                    Alert.AlertCategory.BUDGET_EXCEEDED,
                    Alert.Severity.WARNING,
                    "O consumo ultrapassou o limiar de alerta do orçamento.",
                    "Acompanhar o consumo e revisar projeções do período.",
                    currency,
                    reference,
                    Map.of(
                            "budgetLimit", context.budgetLimit().toPlainString(),
                            "currentSpend", context.currentSpend().toPlainString(),
                            "usagePercentage", usage.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP).toPlainString(),
                            "warningThreshold", warningThreshold.toPlainString()
                    )
            ));
        }

        return Optional.empty();
    }
}
