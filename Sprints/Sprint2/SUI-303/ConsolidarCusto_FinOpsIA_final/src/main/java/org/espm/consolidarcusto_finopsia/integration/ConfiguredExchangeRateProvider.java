package org.espm.consolidarcusto_finopsia.integration;

import org.espm.consolidarcusto_finopsia.domain.ExchangeRate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

@Component
public class ConfiguredExchangeRateProvider implements ExchangeRateProvider {
    private final BigDecimal brlToUsd;
    private final BigDecimal eurToUsd;
    private final LocalDate effectiveDate;
    private final String source;

    public ConfiguredExchangeRateProvider(
            @Value("${finops.fx.brl-to-usd:0.18}") BigDecimal brlToUsd,
            @Value("${finops.fx.eur-to-usd:1.08}") BigDecimal eurToUsd,
            @Value("${finops.fx.effective-date:2026-09-15}") LocalDate effectiveDate,
            @Value("${finops.fx.source:CONFIGURED_RATE}") String source) {
        this.brlToUsd = validateRate(brlToUsd, "BRL");
        this.eurToUsd = validateRate(eurToUsd, "EUR");
        this.effectiveDate = effectiveDate;
        this.source = source;
    }

    @Override
    public ExchangeRate getRate(String fromCurrency, String toCurrency) {
        String from = normalize(fromCurrency);
        String to = normalize(toCurrency);
        if (from.equals(to)) return new ExchangeRate(from, to, BigDecimal.ONE, effectiveDate, source);
        if (!"USD".equals(to)) throw new IllegalArgumentException("Moeda-base suportada: USD");
        return switch (from) {
            case "BRL" -> new ExchangeRate(from, to, brlToUsd, effectiveDate, source);
            case "EUR" -> new ExchangeRate(from, to, eurToUsd, effectiveDate, source);
            default -> throw new IllegalArgumentException("Taxa cambial não configurada para " + from + " -> " + to);
        };
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Moeda obrigatória");
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (normalized.length() != 3) throw new IllegalArgumentException("Moeda deve possuir 3 caracteres");
        return normalized;
    }

    private static BigDecimal validateRate(BigDecimal value, String currency) {
        if (value == null || value.signum() <= 0) throw new IllegalArgumentException("Taxa inválida para " + currency);
        return value;
    }
}
