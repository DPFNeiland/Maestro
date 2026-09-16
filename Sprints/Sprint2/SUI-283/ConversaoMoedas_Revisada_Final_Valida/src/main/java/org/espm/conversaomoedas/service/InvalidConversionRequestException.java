package org.espm.conversaomoedas.service;

public class InvalidConversionRequestException extends RuntimeException {

    public InvalidConversionRequestException(String message) {
        super(message);
    }

    public InvalidConversionRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
