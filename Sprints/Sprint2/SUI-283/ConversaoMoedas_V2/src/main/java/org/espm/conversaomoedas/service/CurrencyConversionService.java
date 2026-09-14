package org.espm.conversaomoedas.service;

import org.espm.conversaomoedas.domain.ConversionRequest;
import org.espm.conversaomoedas.domain.TraceableCurrencyConversion;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class CurrencyConversionService {

    private final ExchangeRateProvider provider;

    public CurrencyConversionService(ExchangeRateProvider provider) {
        this.provider = provider;
    }

    public TraceableCurrencyConversion convert(ConversionRequest request) {
        Optional<BigDecimal> rateOpt = provider.getRate(request.originalCurrency(), request.targetCurrency());

        // Representa taxa indisponível como pendência de domínio
        if (rateOpt.isEmpty()) {
            return new TraceableCurrencyConversion(
                    null, "SYSTEM", LocalDateTime.now(), null,
                    request.originalAmount(), request.originalCurrency(),
                    null, request.targetCurrency(), "PENDING_RATE"
            );
        }

        // Aplica escala e arredondamento (4 casas na taxa, 2 casas no valor)
        BigDecimal rate = rateOpt.get().setScale(4, RoundingMode.HALF_UP);
        BigDecimal targetAmount = request.originalAmount().multiply(rate).setScale(2, RoundingMode.HALF_UP);

        return new TraceableCurrencyConversion(
                UUID.randomUUID().toString(),
                "BACEN_MOCK",
                LocalDateTime.now(),
                rate,
                request.originalAmount(),
                request.originalCurrency(),
                targetAmount,
                request.targetCurrency(),
                "SUCCESS"
        );
    }
}