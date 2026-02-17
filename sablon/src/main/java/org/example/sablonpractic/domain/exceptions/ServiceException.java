package org.example.sablonpractic.domain.exceptions;

public class ServiceException extends RuntimeException {
    public ServiceException() {
        super();
    }

    public ServiceException(String message) {
        super("Service error: " + message);
    }

    public ServiceException(String message, Throwable cause) {
        super("Service error: " + message, cause);
    }

    public ServiceException(Throwable cause) {
        super(cause);
    }
}
