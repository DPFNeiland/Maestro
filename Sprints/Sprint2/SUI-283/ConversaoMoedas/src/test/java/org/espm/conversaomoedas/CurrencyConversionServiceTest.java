package org.espm.conversaomoedas;

import org.espm.conversaomoedas.domain.TraceableCurrencyConversion;
import org.espm.conversaomoedas.service.CurrencyConversionService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyConversionServiceTest {

    private final CurrencyConversionService conversionService = new CurrencyConversionService();

    @Test
    void shouldConvertUSDSuccessfullyWithFullAuditEvidence() {
        BigDecimal original = new BigDecimal("100.00");
        BigDecimal rate = new BigDecimal("5.25");
        LocalDate date = LocalDate.of(2026, 9, 8);

        TraceableCurrencyConversion result = conversionService.convert(
                original, "USD", rate, date, "Central Bank"
        );

        assertNotNull(result);
        assertEquals(original, result.originalValue());
        assertEquals("USD", result.originalCurrency());
        assertEquals(new BigDecimal("525.00"), result.normalizedValue());
        assertEquals(rate, result.exchangeRate());
        assertEquals(date, result.referenceDate());
        assertEquals("Central Bank", result.source());
    }

    @Test
    void shouldConvertEURSuccessfully() {
        BigDecimal original = new BigDecimal("200.00");
        BigDecimal rate = new BigDecimal("5.80");
        LocalDate date = LocalDate.of(2026, 9, 8);

        TraceableCurrencyConversion result = conversionService.convert(
                original, "EUR", rate, date, "ECB"
        );

        assertEquals(new BigDecimal("1160.00"), result.normalizedValue());
        assertEquals("EUR", result.originalCurrency());
    }

    @Test
    void shouldThrowExceptionWhenRateIsMissing() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            conversionService.convert(
                    new BigDecimal("300.00"), "GBP", null, LocalDate.now(), "Unavailable"
            );
        });

        assertTrue(exception.getMessage().contains("Taxa de câmbio ausente"));
    }
}