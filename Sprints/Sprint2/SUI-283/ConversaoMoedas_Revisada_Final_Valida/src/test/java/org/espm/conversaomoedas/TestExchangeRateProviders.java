package org.espm.conversaomoedas;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.espm.conversaomoedas.service.ExchangeRateProvider;
import org.espm.conversaomoedas.service.ExchangeRateQuote;

final class TestExchangeRateProviders {

    private static final LocalDate FIXED_RATE_DATE = LocalDate.of(2026, 9, 16);

    private TestExchangeRateProviders() {
    }

    static ExchangeRateProvider withRate(String rate, String source) {
        return new ExchangeRateProvider() {
            @Override
            public Optional<ExchangeRateQuote> getRate(String original, String target) {
                return Optional.of(new ExchangeRateQuote(new BigDecimal(rate), FIXED_RATE_DATE));
            }

            @Override
            public String source() {
                return source;
            }
        };
    }

    static ExchangeRateProvider failing(RuntimeException failure, String source) {
        return new ExchangeRateProvider() {
            @Override
            public Optional<ExchangeRateQuote> getRate(String original, String target) {
                throw failure;
            }

            @Override
            public String source() {
                return source;
            }
        };
    }

    static ExchangeRateProvider returningNullOptional() {
        return new ExchangeRateProvider() {
            @Override
            public Optional<ExchangeRateQuote> getRate(String original, String target) {
                return null;
            }

            @Override
            public String source() {
                return "INVALID";
            }
        };
    }
}
