package org.microservicemanagement.treetriage.exception.serviceexception;

public class InvalidJwtTokenException extends RuntimeException {
    public InvalidJwtTokenException(String message, Throwable e) {
        super(message, e);
    }

    public InvalidJwtTokenException(String message) {
        super(message);
    }
}
