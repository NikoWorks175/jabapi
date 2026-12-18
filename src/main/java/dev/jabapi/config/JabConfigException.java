package dev.jabapi.config;

public final class JabConfigException extends RuntimeException {

    public JabConfigException(String message) {
        super(message);
    }

    public JabConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
