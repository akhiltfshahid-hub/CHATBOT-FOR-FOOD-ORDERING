package com.college.foodbot.error;

/**
 * Base class for every expected application failure.
 *
 * <p><b>OOP concept: inheritance.</b> Concrete subclasses carry a specific
 * {@link ErrorKind}, so the web layer can translate one family of exceptions
 * into correct HTTP responses without inspecting messages.</p>
 */
public class AppException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final ErrorKind kind;

    public AppException(ErrorKind kind, String message) {
        super(message);
        this.kind = kind;
    }

    public AppException(ErrorKind kind, String message, Throwable cause) {
        super(message, cause);
        this.kind = kind;
    }

    public ErrorKind kind() {
        return kind;
    }
}
