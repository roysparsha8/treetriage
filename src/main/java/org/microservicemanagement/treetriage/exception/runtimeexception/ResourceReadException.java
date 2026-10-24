package org.microservicemanagement.treetriage.exception.runtimeexception;

public class ResourceReadException extends Exception {
    public ResourceReadException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
