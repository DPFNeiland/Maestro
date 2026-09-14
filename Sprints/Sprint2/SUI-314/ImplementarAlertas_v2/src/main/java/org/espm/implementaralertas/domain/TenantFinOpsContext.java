package org.espm.implementaralertas.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TenantFinOpsContext(
        String tenantId,
        String period,
        BigDecimal currentSpend,
        BigDecimal budgetLimit,
        String currency,
        LocalDate licenseExpirationDate,
        BillingInfo billing
) {
}
