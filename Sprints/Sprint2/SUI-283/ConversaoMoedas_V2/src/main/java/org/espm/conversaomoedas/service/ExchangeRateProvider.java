package org.espm.conversaomoedas.service;

import java.math.BigDecimal;
import java.util.Optional;

public interface ExchangeRateProvider {
    Optional<BigDecimal> getRate(String originalCurrency, String targetCurrency);
}