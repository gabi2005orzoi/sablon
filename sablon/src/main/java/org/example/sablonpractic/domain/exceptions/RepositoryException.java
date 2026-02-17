package org.example.sablonpractic.domain.exceptions;

public class RepositoryException extends RuntimeException {
    public RepositoryException() {
        super();
    }

    public RepositoryException(String message) {
        super("Repository error: " + message);
    }

    public RepositoryException(String message, Throwable cause) {
        super("Repository error: " + message, cause);
    }

    public RepositoryException(Throwable cause) {
        super(cause);
    }
}
