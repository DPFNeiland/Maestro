package org.espm.conversaomoedas.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

public record TraceableCurrencyConversion(
        String quoteId,
        String source,
        Instant convertedAt,
        LocalDate rateDate,
        BigDecimal exchangeRate,
        BigDecimal originalAmount,
        String originalCurrency,
        BigDecimal targetAmount,
        String targetCurrency,
        ConversionStatus status
) {

    public TraceableCurrencyConversion {
        requireText(quoteId, "quoteId");
        requireText(source, "source");
        Objects.requireNonNull(convertedAt, "convertedAt é obrigatório");
        if (status != null && status != ConversionStatus.PENDING_RATE) {
            Objects.requireNonNull(rateDate, "rateDate é obrigatório para SUCCESS");
        }

        Objects.requireNonNull(originalAmount, "originalAmount é obrigatório");
        Objects.requireNonNull(originalCurrency, "originalCurrency é obrigatório");
        Objects.requireNonNull(targetCurrency, "targetCurrency é obrigatório");
        Objects.requireNonNull(status, "status é obrigatório");

        if (!originalCurrency.matches("[A-Z]{3}") || !targetCurrency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Códigos de moeda devem ter 3 letras maiúsculas");
        }
        if (originalAmount.signum() <= 0) {
            throw new IllegalArgumentException("originalAmount deve ser maior que zero");
        }
        if (originalAmount.scale() > MonetaryConstraints.MAX_AMOUNT_SCALE) {
            throw new IllegalArgumentException("originalAmount deve ter no máximo 2 casas decimais");
        }
        if (MonetaryConstraints.exceedsAmountIntegerDigitLimit(originalAmount)) {
            throw new IllegalArgumentException("originalAmount deve ter no máximo 18 dígitos inteiros");
        }

        switch (status) {
            case SUCCESS -> validateSuccessfulConversion(rateDate, exchangeRate, targetAmount);
            case PENDING_RATE -> validatePendingConversion(rateDate, exchangeRate, targetAmount);
        }
    }

    private static void validateSuccessfulConversion(LocalDate rateDate, BigDecimal exchangeRate, BigDecimal targetAmount) {
        Objects.requireNonNull(rateDate, "rateDate é obrigatório para SUCCESS");
        Objects.requireNonNull(exchangeRate, "exchangeRate é obrigatório para SUCCESS");
        Objects.requireNonNull(targetAmount, "targetAmount é obrigatório para SUCCESS");

        if (exchangeRate.signum() <= 0 || targetAmount.signum() < 0) {
            throw new IllegalArgumentException("A taxa deve ser maior que zero e o valor final não pode ser negativo");
        }
        if (exchangeRate.scale() > ExchangeRateConstraints.NORMALIZED_SCALE) {
            throw new IllegalArgumentException("exchangeRate deve ter no máximo 4 casas decimais");
        }
        if (targetAmount.scale() > MonetaryConstraints.MAX_AMOUNT_SCALE) {
            throw new IllegalArgumentException("targetAmount deve ter no máximo 2 casas decimais");
        }
        if (MonetaryConstraints.exceedsAmountIntegerDigitLimit(targetAmount)) {
            throw new IllegalArgumentException("targetAmount deve ter no máximo 18 dígitos inteiros");
        }
    }

    private static void validatePendingConversion(LocalDate rateDate, BigDecimal exchangeRate, BigDecimal targetAmount) {
        if (rateDate != null || exchangeRate != null || targetAmount != null) {
            throw new IllegalArgumentException("PENDING_RATE não pode possuir data da cotação, taxa ou valor final");
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " é obrigatório");
        }
    }
}
