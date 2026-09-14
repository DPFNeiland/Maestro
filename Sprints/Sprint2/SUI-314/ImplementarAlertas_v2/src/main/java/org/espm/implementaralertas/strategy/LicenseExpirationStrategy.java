package org.espm.implementaralertas.strategy;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;

@Component
public class LicenseExpirationStrategy implements FinOpsAlertStrategy {

    private final long warningDaysThreshold;

    public LicenseExpirationStrategy(@Value("${finops.alerts.license-warning-days:15}") long warningDaysThreshold) {
        this.warningDaysThreshold = warningDaysThreshold;
    }

    @Override
    public Optional<AlertCandidate> evaluate(TenantFinOpsContext context) {
        if (context.licenseExpirationDate() == null) {
            return Optional.empty();
        }

        LocalDate today = LocalDate.now();
        LocalDate expirationDate = context.licenseExpirationDate();
        long daysUntilExpiration = ChronoUnit.DAYS.between(today, expirationDate);
        String reference = "license:" + expirationDate;

        if (expirationDate.isBefore(today)) {
            return Optional.of(new AlertCandidate(
                    Alert.AlertCategory.LICENSE_EXPIRED,
                    Alert.Severity.CRITICAL,
                    "A licença do tenant está expirada.",
                    "Regularizar ou renovar a licença imediatamente.",
                    context.currency(),
                    reference,
                    Map.of("expirationDate", expirationDate.toString(), "daysUntilExpiration", String.valueOf(daysUntilExpiration))
            ));
        }

        if (daysUntilExpiration <= warningDaysThreshold) {
            return Optional.of(new AlertCandidate(
                    Alert.AlertCategory.LICENSE_EXPIRED,
                    Alert.Severity.WARNING,
                    "A licença do tenant está próxima do vencimento.",
                    "Planejar a renovação da licença antes da data de vencimento.",
                    context.currency(),
                    reference,
                    Map.of(
                            "expirationDate", expirationDate.toString(),
                            "daysUntilExpiration", String.valueOf(daysUntilExpiration),
                            "warningDaysThreshold", String.valueOf(warningDaysThreshold)
                    )
            ));
        }

        return Optional.empty();
    }
}
