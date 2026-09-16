package org.espm.validarlgpd.security;

public class InvalidJwtClaimException extends RuntimeException {
    public InvalidJwtClaimException(String message) { super(message); }
}
