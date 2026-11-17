package org.microservicemanagement.treetriage.exception.serviceexception;

public class IncidentResultNotFoundException extends DataNotFoundException {
    public IncidentResultNotFoundException(String message, Exception ex) {
        super(message, ex);
    }

    public IncidentResultNotFoundException(String message) {
        super(message);
    }
}
