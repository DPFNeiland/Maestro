package org.espm.conversaomoedas.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TraceableCurrencyConversion(
        BigDecimal originalValue,
        String originalCurrency,
        BigDecimal normalizedValue,
        BigDecimal exchangeRate,
        LocalDate referenceDate,
        String source
) {}