package org.microservicemanagement.treetriage.exception.runtimeexception;

public class BatchJobStartException extends Exception {
    public BatchJobStartException(String message) {
        super(message);
    }

    public BatchJobStartException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
