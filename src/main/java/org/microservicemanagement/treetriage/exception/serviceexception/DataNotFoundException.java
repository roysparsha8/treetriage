package org.microservicemanagement.treetriage.exception.serviceexception;

public class DataNotFoundException extends RuntimeException {
    public DataNotFoundException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public DataNotFoundException(String message) {
        super(message);
    }
}
