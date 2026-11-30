package com.college.foodbot.error;

/** Reading or writing the JSON data files failed. */
public class StorageException extends AppException {

    private static final long serialVersionUID = 1L;

    public StorageException(String message, Throwable cause) {
        super(ErrorKind.INTERNAL, message, cause);
    }
}
