package org.microservicemanagement.treetriage.exception.serviceexception;


public class RolesNotFoundException extends DataNotFoundException {
    public RolesNotFoundException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public RolesNotFoundException(String message) {
        super(message);
    }
}
