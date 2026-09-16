package org.espm.consolidarcusto_finopsia.integration;

import org.espm.consolidarcusto_finopsia.domain.ExchangeRate;

public interface ExchangeRateProvider {
    ExchangeRate getRate(String fromCurrency, String toCurrency);
}
