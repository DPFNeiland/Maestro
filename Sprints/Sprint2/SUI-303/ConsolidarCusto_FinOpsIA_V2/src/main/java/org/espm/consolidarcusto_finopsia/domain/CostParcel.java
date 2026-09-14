package org.espm.consolidarcusto_finopsia.domain;

import java.math.BigDecimal;

public record CostParcel(
        String parcelId,
        String tenantId,
        String department,
        String toolOrModel,
        String componentType, // "BILLING", "LICENSE", "GATEWAY"
        BigDecimal originalAmount, // null = Fonte ausente/Indisponível (nunca zero)
        String originalCurrency
) {}