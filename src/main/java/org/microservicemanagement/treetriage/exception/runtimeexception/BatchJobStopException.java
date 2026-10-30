package org.microservicemanagement.treetriage.exception.runtimeexception;

public class BatchJobStopException extends Exception {
    public BatchJobStopException(String message) {
        super(message);
    }

    public BatchJobStopException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
