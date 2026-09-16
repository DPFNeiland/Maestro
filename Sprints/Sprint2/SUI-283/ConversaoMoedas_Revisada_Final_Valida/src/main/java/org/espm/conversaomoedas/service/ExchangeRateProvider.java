package org.espm.conversaomoedas.service;

import java.util.Optional;

public interface ExchangeRateProvider {

    /**
     * Returns the available quote for the pair.
     * An empty Optional means that the provider has no quote available for the requested pair.
     * Integration failures or invalid provider responses must be reported with an exception.
     * Implementations must return a non-null Optional.
     */
    Optional<ExchangeRateQuote> getRate(String originalCurrency, String targetCurrency);

    /**
     * Identifies the provider used to obtain exchange-rate data.
     */
    String source();
}
