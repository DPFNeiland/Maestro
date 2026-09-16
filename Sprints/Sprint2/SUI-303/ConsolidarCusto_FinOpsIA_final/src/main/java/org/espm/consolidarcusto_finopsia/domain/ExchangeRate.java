package org.espm.consolidarcusto_finopsia.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExchangeRate(
        String fromCurrency,
        String toCurrency,
        BigDecimal rate,
        LocalDate effectiveDate,
        String source
) {}
