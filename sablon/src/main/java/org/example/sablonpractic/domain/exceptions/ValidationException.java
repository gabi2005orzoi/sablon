package org.example.sablonpractic.domain.exceptions;

public class ValidationException extends RuntimeException {
    public ValidationException() {
        super();
    }

    public ValidationException(String message) {
        super("Validation error: " + message);
    }

    public ValidationException(String message, Throwable cause) {
        super("Validation error: " + message, cause);
    }

    public ValidationException(Throwable cause) {
        super(cause);
    }
}
