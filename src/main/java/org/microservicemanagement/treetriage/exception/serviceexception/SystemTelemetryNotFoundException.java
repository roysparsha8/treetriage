package org.microservicemanagement.treetriage.exception.serviceexception;

public class SystemTelemetryNotFoundException extends DataNotFoundException {
    public SystemTelemetryNotFoundException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public SystemTelemetryNotFoundException(String message) {
        super(message);
    }
}
