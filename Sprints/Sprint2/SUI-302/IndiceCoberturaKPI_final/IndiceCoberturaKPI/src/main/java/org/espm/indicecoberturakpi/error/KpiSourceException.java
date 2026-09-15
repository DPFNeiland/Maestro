package org.espm.indicecoberturakpi.error;

public class KpiSourceException extends RuntimeException {
    public enum Kind {
        UNAVAILABLE,
        UNAUTHORIZED,
        FORBIDDEN,
        NOT_FOUND,
        INVALID_RESPONSE
    }

    private final Kind kind;

    public KpiSourceException(Kind kind, String message, Throwable cause) {
        super(message, cause);
        this.kind = kind;
    }

    public KpiSourceException(Kind kind, String message) {
        this(kind, message, null);
    }

    public Kind getKind() {
        return kind;
    }
}
