package com.college.foodbot.error;

/** The request is valid but the current state forbids it (e.g. cancelling a delivered order). */
public class ConflictException extends AppException {

    private static final long serialVersionUID = 1L;

    public ConflictException(String message) {
        super(ErrorKind.CONFLICT, message);
    }
}
