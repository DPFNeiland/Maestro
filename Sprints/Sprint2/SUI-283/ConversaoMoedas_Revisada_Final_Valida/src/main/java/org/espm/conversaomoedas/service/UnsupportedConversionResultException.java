package org.espm.conversaomoedas.service;

public class UnsupportedConversionResultException extends RuntimeException {

    public UnsupportedConversionResultException(String message) {
        super(message);
    }
}
