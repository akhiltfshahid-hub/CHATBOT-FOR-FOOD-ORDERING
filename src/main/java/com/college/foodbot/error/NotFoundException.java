package com.college.foodbot.error;

/** A requested item, order or resource does not exist. */
public class NotFoundException extends AppException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(ErrorKind.NOT_FOUND, message);
    }
}
