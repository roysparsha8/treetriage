package org.microservicemanagement.treetriage.exception.serviceexception;

public class PublicKeyRetrievalException extends RuntimeException {
    public PublicKeyRetrievalException(String message, Throwable e) {
        super(message, e);
    }

    public PublicKeyRetrievalException(String message) {
        super(message);
    }
}
