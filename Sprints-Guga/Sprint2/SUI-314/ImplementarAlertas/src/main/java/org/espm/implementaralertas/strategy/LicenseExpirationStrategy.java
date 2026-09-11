package org.espm.implementaralertas.strategy;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

@Component
public class LicenseExpirationStrategy implements FinOpsAlertStrategy {

    private static final int WARNING_DAYS_THRESHOLD = 15;

    @Override
    public Optional<Alert> evaluate(TenantFinOpsContext context) {
        if (context.licenseExpirationDate() == null) {
            return Optional.empty(); // Sem data de licença informada, ignora
        }

        LocalDate today = LocalDate.now();
        LocalDate expirationDate = context.licenseExpirationDate();

        if (expirationDate.isBefore(today)) {
            return Optional.of(Alert.createOpenAlert(
                    context.tenantId(),
                    context.period(),
                    getCategory(),
                    Alert.Severity.CRITICAL,
                    "A licença do tenant expirou em " + expirationDate + "."
            ));
        } else if (!expirationDate.isAfter(today.plusDays(WARNING_DAYS_THRESHOLD))) {
            return Optional.of(Alert.createOpenAlert(
                    context.tenantId(),
                    context.period(),
                    getCategory(),
                    Alert.Severity.WARNING,
                    "A licença do tenant vencerá em breve, na data: " + expirationDate + "."
            ));
        }

        return Optional.empty();
    }

    @Override
    public Alert.AlertCategory getCategory() {
        return Alert.AlertCategory.LICENSE_EXPIRED;
    }
}