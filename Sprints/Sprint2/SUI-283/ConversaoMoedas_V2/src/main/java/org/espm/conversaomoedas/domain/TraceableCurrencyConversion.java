package org.espm.conversaomoedas.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TraceableCurrencyConversion(
        String quoteId,
        String source,
        LocalDateTime date,
        BigDecimal exchangeRate,
        BigDecimal originalAmount,
        String originalCurrency,
        BigDecimal targetAmount,
        String targetCurrency,
        String status // "SUCCESS" ou "PENDING_RATE"
) {}