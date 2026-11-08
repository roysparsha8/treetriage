package org.microservicemanagement.treetriage.exception.runtimeexception;

public class InvalidS3UrlException extends Exception {
    public InvalidS3UrlException(String message) {
        super(message);
    }
}
