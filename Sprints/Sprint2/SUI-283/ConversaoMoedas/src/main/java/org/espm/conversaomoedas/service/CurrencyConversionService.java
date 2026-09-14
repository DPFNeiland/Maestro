package org.espm.conversaomoedas.service;

import org.espm.conversaomoedas.domain.TraceableCurrencyConversion;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class CurrencyConversionService {

    public TraceableCurrencyConversion convert(
            BigDecimal originalValue,
            String originalCurrency,
            BigDecimal exchangeRate,
            LocalDate referenceDate,
            String source) {

        if (exchangeRate == null || exchangeRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Taxa de câmbio ausente ou inválida para a moeda: " + originalCurrency);
        }

        BigDecimal normalizedValue = originalValue.multiply(exchangeRate);

        return new TraceableCurrencyConversion(
                originalValue,
                originalCurrency,
                normalizedValue,
                exchangeRate,
                referenceDate,
                source
        );
    }
}