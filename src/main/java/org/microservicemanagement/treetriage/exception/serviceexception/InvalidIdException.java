package org.microservicemanagement.treetriage.exception.serviceexception;

public class InvalidIdException extends RuntimeException {
    public InvalidIdException(String message, Exception ex) {
        super(message, ex);
    }

    public InvalidIdException(String message) {
        super(message);
    }
}
