package org.microservicemanagement.treetriage.exception.serviceexception;

public class DataNotFoundException extends Exception {
    public DataNotFoundException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public DataNotFoundException(String message) {
        super(message);
    }
}
