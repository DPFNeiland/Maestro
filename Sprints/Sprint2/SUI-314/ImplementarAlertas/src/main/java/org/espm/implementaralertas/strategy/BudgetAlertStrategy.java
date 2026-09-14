package org.espm.implementaralertas.strategy;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Component
public class BudgetAlertStrategy implements FinOpsAlertStrategy {

    private static final BigDecimal WARNING_THRESHOLD = new BigDecimal("0.80");

    @Override
    public Optional<Alert> evaluate(TenantFinOpsContext context) {
        if (context.budgetLimit() == null || context.budgetLimit().compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }

        BigDecimal currentSpend = context.currentSpend() != null ? context.currentSpend() : BigDecimal.ZERO;
        BigDecimal usagePercentage = currentSpend.divide(context.budgetLimit(), 2, RoundingMode.HALF_UP);

        if (usagePercentage.compareTo(BigDecimal.ONE) >= 0) {
            return Optional.of(Alert.createOpenAlert(
                    context.tenantId(),
                    context.period(),
                    getCategory(),
                    Alert.Severity.CRITICAL,
                    "Orçamento de $" + context.budgetLimit() + " foi atingido ou excedido. Consumo atual: $" + currentSpend
            ));
        } else if (usagePercentage.compareTo(WARNING_THRESHOLD) >= 0) {
            return Optional.of(Alert.createOpenAlert(
                    context.tenantId(),
                    context.period(),
                    getCategory(),
                    Alert.Severity.WARNING,
                    "Consumo atingiu " + usagePercentage.multiply(new BigDecimal("100")).intValue() + "% do orçamento de $" + context.budgetLimit()
            ));
        }

        return Optional.empty();
    }

    @Override
    public Alert.AlertCategory getCategory() {
        return Alert.AlertCategory.BUDGET_EXCEEDED;
    }
}