package org.microservicemanagement.treetriage.exception.serviceexception;

public class InvalidOwnUsageException extends RuntimeException {
    public InvalidOwnUsageException(String message, Throwable e) {
        super(message, e);
    }

    public InvalidOwnUsageException(String message) {
        super(message);
    }
}
