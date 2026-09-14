package org.espm.consolidarcusto_finopsia.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CostParcel(
        String sourceType,         // "BILLING", "LICENSE", "GATEWAY"
        BigDecimal originalValue,
        String originalCurrency,
        BigDecimal normalizedValue,
        BigDecimal exchangeRate,
        LocalDate referenceDate,
        String sourceName,
        String tenant,
        String department,
        String toolOrModel,
        boolean available
) {}