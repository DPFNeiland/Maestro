package org.espm.conversaomoedas.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

@Component
@Profile("mock")
public class MockExchangeRateProvider implements ExchangeRateProvider {

    private static final Map<CurrencyPair, ExchangeRateQuote> RATES = Map.of(
            new CurrencyPair("BRL", "USD"), new ExchangeRateQuote(new BigDecimal("0.1850"), LocalDate.of(2026, 1, 1)),
            new CurrencyPair("USD", "BRL"), new ExchangeRateQuote(new BigDecimal("5.4054"), LocalDate.of(2026, 1, 1)),
            new CurrencyPair("EUR", "BRL"), new ExchangeRateQuote(new BigDecimal("5.8500"), LocalDate.of(2026, 1, 1))
    );

    @Override
    public Optional<ExchangeRateQuote> getRate(String originalCurrency, String targetCurrency) {
        return Optional.ofNullable(RATES.get(new CurrencyPair(originalCurrency, targetCurrency)));
    }

    @Override
    public String source() {
        return "MOCK";
    }

    private record CurrencyPair(String original, String target) {
    }
}
