package org.espm.conversaomoedas.service;

import org.espm.conversaomoedas.domain.ConversionRequest;
import org.espm.conversaomoedas.domain.ConversionStatus;
import org.espm.conversaomoedas.domain.MonetaryConstraints;
import org.espm.conversaomoedas.domain.ExchangeRateConstraints;
import org.espm.conversaomoedas.domain.TraceableCurrencyConversion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class CurrencyConversionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CurrencyConversionService.class);
    private static final BigDecimal SAME_CURRENCY_EXCHANGE_RATE = BigDecimal.ONE.setScale(4, RoundingMode.UNNECESSARY);
    private static final String SYSTEM_SOURCE = "SYSTEM";
    private static final String INVALID_PROVIDER_SOURCE_MESSAGE = "O provider retornou uma origem inválida";
    private static final String INVALID_PROVIDER_RESPONSE_MESSAGE = "O provider retornou uma resposta inválida";

    private final ExchangeRateProvider provider;
    private final Clock clock;

    public CurrencyConversionService(ExchangeRateProvider provider, Clock clock) {
        this.provider = Objects.requireNonNull(provider, "provider é obrigatório");
        this.clock = Objects.requireNonNull(clock, "clock é obrigatório");
    }

    public TraceableCurrencyConversion convert(ConversionRequest request) {
        validateRequest(request);

        String originalCurrency = request.originalCurrency();
        String targetCurrency = request.targetCurrency();
        Instant convertedAt = clock.instant();
        String quoteId = UUID.randomUUID().toString();

        if (originalCurrency.equals(targetCurrency)) {
            BigDecimal targetAmount = request.originalAmount()
                    .multiply(SAME_CURRENCY_EXCHANGE_RATE)
                    .setScale(MonetaryConstraints.MAX_AMOUNT_SCALE, RoundingMode.HALF_UP);

            return new TraceableCurrencyConversion(
                    quoteId,
                    SYSTEM_SOURCE,
                    convertedAt,
                    convertedAt.atZone(clock.getZone()).toLocalDate(),
                    SAME_CURRENCY_EXCHANGE_RATE,
                    request.originalAmount(),
                    originalCurrency,
                    targetAmount,
                    targetCurrency,
                    ConversionStatus.SUCCESS
            );
        }

        String providerSource = fetchProviderSource();
        Optional<ExchangeRateQuote> quoteOpt = fetchProviderQuote(originalCurrency, targetCurrency);

        if (quoteOpt.isEmpty()) {
            return new TraceableCurrencyConversion(
                    quoteId,
                    providerSource,
                    convertedAt,
                    null,
                    request.originalAmount(),
                    originalCurrency,
                    null,
                    targetCurrency,
                    ConversionStatus.PENDING_RATE
            );
        }

        ExchangeRateQuote quote = quoteOpt.get();
        LocalDate rateDate = quote.rateDate();
        BigDecimal rawRate = quote.rate();
        BigDecimal rate = rawRate.setScale(ExchangeRateConstraints.NORMALIZED_SCALE, RoundingMode.HALF_UP);
        if (rate.signum() <= 0 || ExchangeRateConstraints.exceedsRateIntegerDigitLimit(rate)) {
            throw new ExchangeRateProviderException(
                    "A taxa informada pelo provider não possui precisão suficiente para o formato suportado");
        }

        BigDecimal targetAmount = request.originalAmount()
                .multiply(rate)
                .setScale(MonetaryConstraints.MAX_AMOUNT_SCALE, RoundingMode.HALF_UP);

        validateResultAmount(targetAmount);

        return new TraceableCurrencyConversion(
                quoteId,
                providerSource,
                convertedAt,
                rateDate,
                rate,
                request.originalAmount(),
                originalCurrency,
                targetAmount,
                targetCurrency,
                ConversionStatus.SUCCESS
        );
    }

    private String fetchProviderSource() {
        try {
            String source = provider.source();
            if (source == null || source.isBlank()) {
                throw new ExchangeRateProviderException(INVALID_PROVIDER_SOURCE_MESSAGE);
            }
            return source.trim();
        } catch (ExchangeRateProviderException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            LOGGER.error("Falha inesperada ao obter a origem do provider de câmbio", ex);
            throw new ExchangeRateProviderException(INVALID_PROVIDER_SOURCE_MESSAGE, ex);
        }
    }

    private Optional<ExchangeRateQuote> fetchProviderQuote(String originalCurrency, String targetCurrency) {
        try {
            Optional<ExchangeRateQuote> quote = provider.getRate(originalCurrency, targetCurrency);
            if (quote == null) {
                throw new ExchangeRateProviderException(INVALID_PROVIDER_RESPONSE_MESSAGE);
            }
            return quote;
        } catch (ExchangeRateProviderException ex) {
            throw ex;
        } catch (ExchangeRateProviderRequestException ex) {
            throw new InvalidConversionRequestException("Código de moeda não suportado pelo provider de câmbio", ex);
        } catch (RuntimeException ex) {
            LOGGER.error("Falha inesperada ao consultar a taxa no provider de câmbio", ex);
            throw new ExchangeRateProviderException("O provider não conseguiu consultar a taxa de câmbio", ex);
        }
    }

    private void validateResultAmount(BigDecimal targetAmount) {
        if (MonetaryConstraints.exceedsAmountIntegerDigitLimit(targetAmount)) {
            throw new UnsupportedConversionResultException(
                    "O valor convertido excede o limite de 18 dígitos inteiros suportado");
        }
    }

    private void validateRequest(ConversionRequest request) {
        if (request == null) {
            throw new InvalidConversionRequestException("A requisição é obrigatória");
        }

        if (request.originalAmount() == null) {
            throw new InvalidConversionRequestException("O valor original é obrigatório");
        }
        if (request.originalAmount().signum() <= 0) {
            throw new InvalidConversionRequestException("O valor original deve ser maior que zero");
        }
        if (request.originalAmount().scale() > MonetaryConstraints.MAX_AMOUNT_SCALE) {
            throw new InvalidConversionRequestException(
                    "O valor original deve ter no máximo " + MonetaryConstraints.MAX_AMOUNT_SCALE + " casas decimais");
        }
        if (MonetaryConstraints.exceedsAmountIntegerDigitLimit(request.originalAmount())) {
            throw new InvalidConversionRequestException("O valor original deve ter no máximo 18 dígitos inteiros");
        }

        validateCurrency(request.originalCurrency(), "moeda original");
        validateCurrency(request.targetCurrency(), "moeda-alvo");
    }

    private void validateCurrency(String currency, String label) {
        if (currency == null || !currency.matches("[A-Z]{3}")) {
            throw new InvalidConversionRequestException("Código da " + label + " inválido");
        }
    }
}
