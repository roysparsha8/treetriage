package org.microservicemanagement.treetriage.exception.runtimeexception;

public class OnnxRuntimeConfigurationException extends Exception {
    public OnnxRuntimeConfigurationException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
