package com.college.foodbot.error;

/** Input failed a business rule (blank name, bad phone, empty cart...). */
public class ValidationException extends AppException {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(ErrorKind.VALIDATION, message);
    }
}
