package org.microservicemanagement.treetriage.exception.serviceexception;

public class InvalidIdHashException extends Exception {
    public InvalidIdHashException(String message, Exception ex) {
        super(message, ex);
    }

    public InvalidIdHashException(String message) {
        super(message);
    }
}
