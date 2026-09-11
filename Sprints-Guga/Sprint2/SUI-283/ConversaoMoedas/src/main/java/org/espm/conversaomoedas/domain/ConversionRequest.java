package org.espm.conversaomoedas.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ConversionRequest(
        BigDecimal originalValue,
        String originalCurrency,
        BigDecimal exchangeRate,
        LocalDate referenceDate,
        String source
) {}