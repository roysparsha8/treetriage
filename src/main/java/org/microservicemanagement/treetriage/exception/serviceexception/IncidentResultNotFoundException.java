package org.microservicemanagement.treetriage.exception.serviceexception;

public class IncidentResultNotFoundException extends DataNotFoundException {
    public IncidentResultNotFoundException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public IncidentResultNotFoundException(String message) {
        super(message);
    }
}
