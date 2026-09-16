package org.espm.conversaomoedas;

import org.espm.conversaomoedas.service.ExchangeRateQuote;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExchangeRateQuoteTest {

    @Test
    void shouldAcceptRateWithMoreThanFourFractionDigitsBeforeServiceRounding() {
        assertDoesNotThrow(() -> new ExchangeRateQuote(new BigDecimal("0.18506"), LocalDate.of(2026, 9, 16)));
    }

    @Test
    void shouldAcceptRateAtIntegerDigitLimit() {
        assertDoesNotThrow(() -> new ExchangeRateQuote(new BigDecimal("999999999999999999.999999"), LocalDate.of(2026, 9, 16)));
    }

    @Test
    void shouldRejectRateAboveIntegerDigitLimit() {
        assertThrows(IllegalArgumentException.class,
                () -> new ExchangeRateQuote(new BigDecimal("1000000000000000000.0000"), LocalDate.of(2026, 9, 16)));
    }

    @Test
    void shouldRejectZeroRate() {
        assertThrows(IllegalArgumentException.class,
                () -> new ExchangeRateQuote(BigDecimal.ZERO, LocalDate.of(2026, 9, 16)));
    }

    @Test
    void shouldRejectNegativeRate() {
        assertThrows(IllegalArgumentException.class,
                () -> new ExchangeRateQuote(new BigDecimal("-0.1000"), LocalDate.of(2026, 9, 16)));
    }
}
