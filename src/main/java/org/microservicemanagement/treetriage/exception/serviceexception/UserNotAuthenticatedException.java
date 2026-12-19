package org.microservicemanagement.treetriage.exception.serviceexception;

public class UserNotAuthenticatedException extends RuntimeException {
    public UserNotAuthenticatedException(String message, Throwable e) {
        super(message, e);
    }

    public UserNotAuthenticatedException(String message) {
        super(message);
    }
}
