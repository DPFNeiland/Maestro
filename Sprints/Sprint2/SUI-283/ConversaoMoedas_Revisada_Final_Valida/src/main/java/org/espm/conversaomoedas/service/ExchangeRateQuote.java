package org.espm.conversaomoedas.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

import org.espm.conversaomoedas.domain.ExchangeRateConstraints;

public record ExchangeRateQuote(BigDecimal rate, LocalDate rateDate) {

    public ExchangeRateQuote {
        Objects.requireNonNull(rate, "rate é obrigatório");
        Objects.requireNonNull(rateDate, "rateDate é obrigatório");
        if (rate.signum() <= 0) {
            throw new IllegalArgumentException("rate deve ser maior que zero");
        }
        if (ExchangeRateConstraints.exceedsRateIntegerDigitLimit(rate)) {
            throw new IllegalArgumentException("rate deve ter no máximo 18 dígitos inteiros");
        }
    }
}
