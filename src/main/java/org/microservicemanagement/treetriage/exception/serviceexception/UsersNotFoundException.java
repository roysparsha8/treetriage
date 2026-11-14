package org.microservicemanagement.treetriage.exception.serviceexception;

public class UsersNotFoundException extends DataNotFoundException {
    public UsersNotFoundException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public UsersNotFoundException(String message) {
        super(message);
    }
}
