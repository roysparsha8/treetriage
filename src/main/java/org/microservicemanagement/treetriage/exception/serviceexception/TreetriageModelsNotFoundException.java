package org.microservicemanagement.treetriage.exception.serviceexception;

public class TreetriageModelsNotFoundException extends DataNotFoundException {
    public TreetriageModelsNotFoundException(String message, Throwable throwable) {
        super(message, throwable);
    }

    public TreetriageModelsNotFoundException(String message) {
        super(message);
    }
}
