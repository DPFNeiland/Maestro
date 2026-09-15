package org.espm.indicecoberturakpi.error;

public class UnauthorizedTenantException extends RuntimeException {
    public UnauthorizedTenantException(String message) {
        super(message);
    }
}
