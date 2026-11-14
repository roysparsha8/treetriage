package org.microservicemanagement.treetriage.exception.serviceexception;

public class UsersRolesNotFoundException extends DataNotFoundException {
    public UsersRolesNotFoundException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public UsersRolesNotFoundException(String message) {
        super(message);
    }
}
