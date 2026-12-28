package org.microservicemanagement.treetriage.exception.serviceexception;

public class InvalidOAuthEmailException extends RuntimeException {
    public InvalidOAuthEmailException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public InvalidOAuthEmailException(String message) {
        super(message);
    }

}
