package org.microservicemanagement.treetriage.exception.serviceexception;

public class ObjectMapperException extends RuntimeException {
    public ObjectMapperException(String message, Throwable e) {
        super(message, e);
    }

    public ObjectMapperException(String message) {
        super(message);
    }

}
