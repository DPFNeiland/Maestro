package org.espm.conversaomoedas.service;

public class ExchangeRateProviderException extends RuntimeException {
    public ExchangeRateProviderException(String message, Throwable cause) {
        super(message, cause);
    }

    public ExchangeRateProviderException(String message) {
        super(message);
    }
}
