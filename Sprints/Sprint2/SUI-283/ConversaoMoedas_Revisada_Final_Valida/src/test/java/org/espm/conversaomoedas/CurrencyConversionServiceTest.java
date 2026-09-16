package org.espm.conversaomoedas;

import org.espm.conversaomoedas.domain.ConversionRequest;
import org.espm.conversaomoedas.domain.ConversionStatus;
import org.espm.conversaomoedas.domain.TraceableCurrencyConversion;
import org.espm.conversaomoedas.service.CurrencyConversionService;
import org.espm.conversaomoedas.service.ExchangeRateProvider;
import org.espm.conversaomoedas.service.ExchangeRateProviderException;
import org.espm.conversaomoedas.service.ExchangeRateQuote;
import org.espm.conversaomoedas.service.InvalidConversionRequestException;
import org.espm.conversaomoedas.service.MockExchangeRateProvider;
import org.espm.conversaomoedas.service.UnsupportedConversionResultException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CurrencyConversionServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-09-16T09:00:00Z");
    private final Clock fixedClock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
    private final CurrencyConversionService service =
            new CurrencyConversionService(new MockExchangeRateProvider(), fixedClock);

    @Test
    void shouldConvertBrlToUsdWithCorrectScaleAndDeterminism() {
        TraceableCurrencyConversion result = service.convert(
                new ConversionRequest(new BigDecimal("100.00"), "BRL", "USD"));

        assertEquals(ConversionStatus.SUCCESS, result.status());
        assertEquals("MOCK", result.source());
        assertEquals(new BigDecimal("100.00"), result.originalAmount());
        assertEquals("BRL", result.originalCurrency());
        assertEquals(new BigDecimal("18.50"), result.targetAmount());
        assertEquals("USD", result.targetCurrency());
        assertEquals(new BigDecimal("0.1850"), result.exchangeRate());
        assertEquals(LocalDate.of(2026, 1, 1), result.rateDate());
        assertEquals(FIXED_INSTANT, result.convertedAt());
        assertNotNull(result.quoteId());
    }

    @Test
    void shouldProduceSameConversionResultWhenReprocessedWithSameRate() {
        ConversionRequest request = new ConversionRequest(
                new BigDecimal("100.00"), "BRL", "USD");

        TraceableCurrencyConversion first = service.convert(request);
        TraceableCurrencyConversion second = service.convert(request);

        assertEquals(first.originalAmount(), second.originalAmount());
        assertEquals(first.originalCurrency(), second.originalCurrency());
        assertEquals(first.targetAmount(), second.targetAmount());
        assertEquals(first.targetCurrency(), second.targetCurrency());
        assertEquals(first.exchangeRate(), second.exchangeRate());
        assertEquals(first.rateDate(), second.rateDate());
        assertEquals(first.source(), second.source());
        assertNotEquals(first.quoteId(), second.quoteId(), "Cada processamento deve manter seu próprio identificador de rastreio");
    }

    @Test
    void shouldNormalizeLowercaseCurrencies() {
        TraceableCurrencyConversion result = service.convert(
                new ConversionRequest(new BigDecimal("100"), "brl", "usd"));

        assertEquals(ConversionStatus.SUCCESS, result.status());
        assertEquals("BRL", result.originalCurrency());
        assertEquals("USD", result.targetCurrency());
    }

    @Test
    void shouldConvertSameCurrencyWithRateOneWithoutCallingProvider() {
        ExchangeRateProvider provider = mock(ExchangeRateProvider.class);
        CurrencyConversionService isolatedService = new CurrencyConversionService(provider, fixedClock);

        TraceableCurrencyConversion result = isolatedService.convert(
                new ConversionRequest(new BigDecimal("100.00"), "BRL", "brl"));

        assertEquals(ConversionStatus.SUCCESS, result.status());
        assertEquals(new BigDecimal("1.0000"), result.exchangeRate());
        assertEquals("SYSTEM", result.source());
        assertEquals(new BigDecimal("100.00"), result.targetAmount());
        assertEquals(new BigDecimal("100.00"), result.originalAmount());
        assertEquals("BRL", result.originalCurrency());
        assertEquals("BRL", result.targetCurrency());
        assertEquals(FIXED_INSTANT.atZone(ZoneOffset.UTC).toLocalDate(), result.rateDate());
        verifyNoInteractions(provider);
    }

    @Test
    void shouldReturnPendingStatusWhenRateIsUnavailable() {
        TraceableCurrencyConversion result = service.convert(
                new ConversionRequest(new BigDecimal("100.00"), "BRL", "JPY"));

        assertEquals(ConversionStatus.PENDING_RATE, result.status());
        assertNull(result.targetAmount());
        assertNull(result.exchangeRate());
        assertNotNull(result.quoteId());
        assertEquals("MOCK", result.source());
        assertEquals(FIXED_INSTANT, result.convertedAt());
        assertEquals(new BigDecimal("100.00"), result.originalAmount());
        assertEquals("BRL", result.originalCurrency());
        assertEquals("JPY", result.targetCurrency());
        assertNull(result.rateDate());
        assertNull(result.exchangeRate());
        assertNull(result.targetAmount());
    }

    @Test
    void shouldKeepRateAbsenceDistinctFromProviderFailure() {
        ExchangeRateProvider noRateProvider = mock(ExchangeRateProvider.class);
        when(noRateProvider.source()).thenReturn("TEST_PROVIDER");
        when(noRateProvider.getRate("BRL", "JPY")).thenReturn(Optional.empty());

        CurrencyConversionService noRateService = new CurrencyConversionService(noRateProvider, fixedClock);
        TraceableCurrencyConversion pending = noRateService.convert(
                new ConversionRequest(new BigDecimal("100.00"), "BRL", "JPY"));

        assertEquals(ConversionStatus.PENDING_RATE, pending.status());
        assertNull(pending.targetAmount());
        assertNull(pending.exchangeRate());
        assertNull(pending.rateDate());
        verify(noRateProvider).source();
        verify(noRateProvider).getRate("BRL", "JPY");
    }

    @Test
    void shouldKeepSameCurrencyRuleExplicitAndTraceable() {
        ExchangeRateProvider provider = mock(ExchangeRateProvider.class);
        CurrencyConversionService sameCurrencyService = new CurrencyConversionService(provider, fixedClock);

        TraceableCurrencyConversion result = sameCurrencyService.convert(
                new ConversionRequest(new BigDecimal("100.00"), "BRL", "BRL"));

        assertEquals(ConversionStatus.SUCCESS, result.status());
        assertEquals(new BigDecimal("1.0000"), result.exchangeRate());
        assertEquals(new BigDecimal("100.00"), result.originalAmount());
        assertEquals("BRL", result.originalCurrency());
        assertEquals(new BigDecimal("100.00"), result.targetAmount());
        assertEquals("BRL", result.targetCurrency());
        assertEquals(FIXED_INSTANT.atZone(ZoneOffset.UTC).toLocalDate(), result.rateDate());
        assertEquals("SYSTEM", result.source());
        verifyNoInteractions(provider);
    }

    @Test
    void shouldRoundProviderRateBeforeCalculating() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.withRate("0.18506", "REAL_PROVIDER"), fixedClock);

        TraceableCurrencyConversion result = isolatedService.convert(
                new ConversionRequest(new BigDecimal("100.00"), "BRL", "USD"));

        assertEquals(new BigDecimal("0.1851"), result.exchangeRate());
        assertEquals(new BigDecimal("18.51"), result.targetAmount());
        assertEquals("REAL_PROVIDER", result.source());
    }

    @ParameterizedTest
    @CsvSource({
            "0.18504,0.1850",
            "0.18505,0.1851",
            "0.18506,0.1851"
    })
    void shouldApplyHalfUpRoundingToProviderRate(String rawRate, String normalizedRate) {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.withRate(rawRate, "REAL_PROVIDER"), fixedClock);

        TraceableCurrencyConversion result = isolatedService.convert(
                new ConversionRequest(new BigDecimal("100.00"), "BRL", "USD"));

        assertEquals(new BigDecimal(normalizedRate), result.exchangeRate());
    }

    @Test
    void shouldWrapUnexpectedProviderFailure() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.failing(new IllegalStateException("internal provider failure"), "REAL_PROVIDER"), fixedClock);

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> isolatedService.convert(new ConversionRequest(new BigDecimal("100"), "BRL", "USD")));

        assertEquals("O provider não conseguiu consultar a taxa de câmbio", exception.getMessage());
    }

    @Test
    void shouldWrapUnexpectedProviderQuoteConstructionFailure() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.failing(new IllegalArgumentException("invalid provider quote"), "INVALID"), fixedClock);

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> isolatedService.convert(new ConversionRequest(new BigDecimal("100"), "BRL", "USD")));

        assertEquals("O provider não conseguiu consultar a taxa de câmbio", exception.getMessage());
        assertInstanceOf(IllegalArgumentException.class, exception.getCause());
    }

    @Test
    void shouldRejectProviderRateAboveIntegerDigitLimit() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.failing(new IllegalArgumentException("rate too large"), "REAL_PROVIDER"), fixedClock);

        ExchangeRateProviderException exception = assertThrows(ExchangeRateProviderException.class,
                () -> isolatedService.convert(new ConversionRequest(new BigDecimal("100.00"), "BRL", "USD")));

        assertEquals("O provider não conseguiu consultar a taxa de câmbio", exception.getMessage());
        assertInstanceOf(IllegalArgumentException.class, exception.getCause());
    }

    @Test
    void shouldRejectNormalizedProviderRateThatOverflowsSupportedMagnitude() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.withRate("999999999999999999.9999", "REAL_PROVIDER"), fixedClock);

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> isolatedService.convert(new ConversionRequest(new BigDecimal("1.00"), "BRL", "USD")));

        assertEquals(
                "A taxa informada pelo provider não possui precisão suficiente para o formato suportado",
                exception.getMessage());
    }

    @Test
    void shouldTranslateProviderRequestFailureOnlyForRateLookup() {
        ExchangeRateProvider provider = new ExchangeRateProvider() {
            @Override
            public Optional<ExchangeRateQuote> getRate(String original, String target) {
                throw new ExchangeRateProviderRequestException("Código de moeda não suportado");
            }

            @Override
            public String source() {
                return "REAL_PROVIDER";
            }
        };

        CurrencyConversionService isolatedService = new CurrencyConversionService(provider, fixedClock);

        InvalidConversionRequestException exception = assertThrows(
                InvalidConversionRequestException.class,
                () -> isolatedService.convert(new ConversionRequest(new BigDecimal("100"), "BRL", "USD")));

        assertEquals("Código de moeda não suportado pelo provider de câmbio", exception.getMessage());
    }

    @Test
    void shouldTreatUnexpectedFailureFromProviderSourceAsProviderFailure() {
        ExchangeRateProvider provider = new ExchangeRateProvider() {
            @Override
            public Optional<ExchangeRateQuote> getRate(String original, String target) {
                return Optional.empty();
            }

            @Override
            public String source() {
                throw new IllegalStateException("internal source failure");
            }
        };

        CurrencyConversionService isolatedService = new CurrencyConversionService(provider, fixedClock);

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> isolatedService.convert(new ConversionRequest(new BigDecimal("100"), "BRL", "USD")));

        assertEquals("O provider retornou uma origem inválida", exception.getMessage());
        assertInstanceOf(IllegalStateException.class, exception.getCause());
    }

    @Test
    void shouldRejectProviderReturningNullOptional() {
        CurrencyConversionService invalidService = new CurrencyConversionService(TestExchangeRateProviders.returningNullOptional(), fixedClock);

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> invalidService.convert(new ConversionRequest(new BigDecimal("100"), "BRL", "USD")));

        assertEquals("O provider retornou uma resposta inválida", exception.getMessage());
    }

    @Test
    void shouldPropagateProviderFailureAsDomainSpecificException() {
        CurrencyConversionService failingService = new CurrencyConversionService(
                new ExchangeRateProvider() {
                    @Override
                    public Optional<ExchangeRateQuote> getRate(String original, String target) {
                        throw new ExchangeRateProviderException("timeout");
                    }

                    @Override
                    public String source() {
                        return "REAL_PROVIDER";
                    }
                }, fixedClock);

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> failingService.convert(new ConversionRequest(new BigDecimal("100"), "BRL", "USD")));

        assertEquals("timeout", exception.getMessage());
    }

    @Test
    void shouldTranslateProviderRequestFailureToInvalidConversionRequest() {
        CurrencyConversionService invalidService = new CurrencyConversionService(
                TestExchangeRateProviders.failing(new ExchangeRateProviderRequestException("Código de moeda não suportado"), "FRANKFURTER"),
                fixedClock);

        InvalidConversionRequestException exception = assertThrows(
                InvalidConversionRequestException.class,
                () -> invalidService.convert(new ConversionRequest(new BigDecimal("100"), "BRL", "ZZZ")));

        assertEquals("Código de moeda não suportado pelo provider de câmbio", exception.getMessage());
    }

    @Test
    void shouldRejectNullRequest() {
        assertThrows(InvalidConversionRequestException.class, () -> service.convert(null));
    }

    @Test
    void shouldRejectInvalidCurrencyCode() {
        assertThrows(InvalidConversionRequestException.class,
                () -> service.convert(new ConversionRequest(new BigDecimal("100"), "BR", "USD")));
    }

    @Test
    void shouldRejectNonPositiveAmountWhenServiceIsUsedDirectly() {
        assertThrows(InvalidConversionRequestException.class,
                () -> service.convert(new ConversionRequest(new BigDecimal("0.00"), "BRL", "USD")));
        assertThrows(InvalidConversionRequestException.class,
                () -> service.convert(new ConversionRequest(new BigDecimal("-1.00"), "BRL", "USD")));
    }

    @Test
    void shouldRejectAmountWithMoreThanTwoFractionDigitsWhenServiceIsUsedDirectly() {
        assertThrows(InvalidConversionRequestException.class,
                () -> service.convert(new ConversionRequest(new BigDecimal("1.001"), "BRL", "USD")));
    }

    @Test
    void shouldAcceptAmountAtMaximumIntegerDigitLimitWhenServiceIsUsedDirectly() {
        TraceableCurrencyConversion result = service.convert(
                new ConversionRequest(new BigDecimal("999999999999999999.99"), "BRL", "USD"));

        assertEquals(ConversionStatus.SUCCESS, result.status());
        assertEquals(new BigDecimal("185000000000000000.00"), result.targetAmount());
    }

    @Test
    void shouldRejectAmountAboveIntegerDigitLimitWhenServiceIsUsedDirectly() {
        assertThrows(InvalidConversionRequestException.class,
                () -> service.convert(new ConversionRequest(new BigDecimal("1000000000000000000.00"), "BRL", "USD")));
    }

    @Test
    void shouldRequireRateDateForSuccessfulConversion() {
        assertThrows(IllegalArgumentException.class, () -> new TraceableCurrencyConversion(
                "quote", "MOCK", FIXED_INSTANT, null, new BigDecimal("0.1850"),
                new BigDecimal("100"), "BRL", new BigDecimal("18.50"), "USD",
                ConversionStatus.SUCCESS));
    }

    @Test
    void shouldRejectInvalidDomainState() {
        assertThrows(IllegalArgumentException.class, () -> new TraceableCurrencyConversion(
                "quote", "MOCK", FIXED_INSTANT, null, null, new BigDecimal("100"), "BRL",
                new BigDecimal("18.50"), "USD", ConversionStatus.PENDING_RATE));
    }

    @Test
    void shouldRejectProviderWithBlankSource() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.withRate("0.1850", " "), fixedClock);

        assertThrows(ExchangeRateProviderException.class, () -> isolatedService.convert(
                new ConversionRequest(new BigDecimal("100.00"), "BRL", "USD")));
    }

    @Test
    void shouldAllowPositiveConversionRoundedToZero() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.withRate("0.0001", "REAL_PROVIDER"), fixedClock);

        TraceableCurrencyConversion result = isolatedService.convert(
                new ConversionRequest(new BigDecimal("0.01"), "BRL", "USD"));

        assertEquals(ConversionStatus.SUCCESS, result.status());
        assertEquals(new BigDecimal("0.0001"), result.exchangeRate());
        assertEquals(new BigDecimal("0.00"), result.targetAmount());
    }

    @Test
    void shouldRejectProviderRateThatRoundsToZero() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.withRate("0.00001", "REAL_PROVIDER"), fixedClock);

        ExchangeRateProviderException exception = assertThrows(ExchangeRateProviderException.class,
                () -> isolatedService.convert(new ConversionRequest(new BigDecimal("100.00"), "BRL", "USD")));

        assertEquals("A taxa informada pelo provider não possui precisão suficiente para o formato suportado",
                exception.getMessage());
    }

    @Test
    void shouldWrapUnexpectedProviderSourceFailure() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                new ExchangeRateProvider() {
                    @Override
                    public Optional<ExchangeRateQuote> getRate(String original, String target) {
                        return Optional.of(new ExchangeRateQuote(new BigDecimal("0.1850"), LocalDate.of(2026, 9, 16)));
                    }

                    @Override
                    public String source() {
                        throw new IllegalArgumentException("invalid provider source");
                    }
                }, fixedClock);

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> isolatedService.convert(new ConversionRequest(new BigDecimal("100"), "BRL", "USD")));

        assertEquals("O provider retornou uma origem inválida", exception.getMessage());
        assertInstanceOf(IllegalArgumentException.class, exception.getCause());
    }

    @Test
    void shouldTrimProviderSource() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.withRate("0.1850", "  REAL_PROVIDER  "), fixedClock);

        TraceableCurrencyConversion result = isolatedService.convert(
                new ConversionRequest(new BigDecimal("100.00"), "BRL", "USD"));

        assertEquals("REAL_PROVIDER", result.source());
    }

    @Test
    void shouldAcceptAmountAtIntegerDigitLimitWhenResultFits() {
        CurrencyConversionService isolatedService = new CurrencyConversionService(
                TestExchangeRateProviders.withRate("0.0001", "REAL_PROVIDER"), fixedClock);

        TraceableCurrencyConversion result = isolatedService.convert(
                new ConversionRequest(new BigDecimal("999999999999999999.99"), "BRL", "USD"));

        assertEquals(new BigDecimal("0.00"), result.targetAmount());
        assertEquals(new BigDecimal("0.0001"), result.exchangeRate());
    }

    @Test
    void shouldRejectConvertedAmountAboveIntegerDigitLimit() {
        assertThrows(UnsupportedConversionResultException.class,
                () -> service.convert(new ConversionRequest(
                        new BigDecimal("999999999999999999.99"), "EUR", "BRL")));
    }

    @Test
    void shouldRejectDomainResultWithMoreThan18IntegerDigits() {
        assertThrows(IllegalArgumentException.class, () -> new TraceableCurrencyConversion(
                "quote", "MOCK", FIXED_INSTANT, java.time.LocalDate.of(2026, 9, 16), new BigDecimal("5.8500"),
                new BigDecimal("999999999999999999.99"), "EUR",
                new BigDecimal("5850000000000000000.00"), "BRL", ConversionStatus.SUCCESS));
    }

}
