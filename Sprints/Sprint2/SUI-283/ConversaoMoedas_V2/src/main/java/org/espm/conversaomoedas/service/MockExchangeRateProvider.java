package org.espm.conversaomoedas.service;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Optional;

@Component
public class MockExchangeRateProvider implements ExchangeRateProvider {
    @Override
    public Optional<BigDecimal> getRate(String original, String target) {
        if (original.equals("BRL") && target.equals("USD")) return Optional.of(new BigDecimal("0.1850"));
        if (original.equals("USD") && target.equals("BRL")) return Optional.of(new BigDecimal("5.4054"));
        if (original.equals("EUR") && target.equals("BRL")) return Optional.of(new BigDecimal("5.8500"));
        return Optional.empty(); // Representa taxa indisponível
    }
}