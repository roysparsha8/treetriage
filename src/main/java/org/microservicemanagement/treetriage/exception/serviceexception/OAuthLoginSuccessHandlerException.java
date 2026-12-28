package org.microservicemanagement.treetriage.exception.serviceexception;

public class OAuthLoginSuccessHandlerException extends RuntimeException {
    public OAuthLoginSuccessHandlerException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public OAuthLoginSuccessHandlerException(String message) {
        super(message);
    }

}
