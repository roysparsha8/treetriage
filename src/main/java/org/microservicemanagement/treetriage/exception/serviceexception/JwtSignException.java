package org.microservicemanagement.treetriage.exception.serviceexception;

public class JwtSignException extends RuntimeException {
    public JwtSignException(String message, Throwable e) {
        super(message, e);
    }

    public JwtSignException(String message) {
        super(message);
    }
}
