package org.espm.conversaomoedas;

import org.espm.conversaomoedas.domain.ConversionRequest;
import org.espm.conversaomoedas.domain.TraceableCurrencyConversion;
import org.espm.conversaomoedas.service.CurrencyConversionService;
import org.espm.conversaomoedas.service.MockExchangeRateProvider;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyConversionServiceTest {

    private final CurrencyConversionService service = new CurrencyConversionService(new MockExchangeRateProvider());

    @Test
    void shouldConvertBrlToUsdWithCorrectScaleAndDeterminism() {
        ConversionRequest request = new ConversionRequest(new BigDecimal("100.00"), "BRL", "USD");
        TraceableCurrencyConversion result = service.convert(request);

        assertEquals("SUCCESS", result.status());
        assertEquals("BACEN_MOCK", result.source());
        assertEquals(new BigDecimal("18.50"), result.targetAmount()); // 100 * 0.1850 = 18.50
        assertEquals(new BigDecimal("0.1850"), result.exchangeRate());
        assertNotNull(result.quoteId());
    }

    @Test
    void shouldReturnPendingStatusWhenRateIsUnavailable() {
        ConversionRequest request = new ConversionRequest(new BigDecimal("100.00"), "BRL", "JPY");
        TraceableCurrencyConversion result = service.convert(request);

        assertEquals("PENDING_RATE", result.status());
        assertNull(result.targetAmount());
        assertNull(result.exchangeRate());
        assertNull(result.quoteId());
    }
}