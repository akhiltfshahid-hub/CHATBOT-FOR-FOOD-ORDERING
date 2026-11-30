package com.college.foodbot.error;

/**
 * Categories used by the HTTP layer to choose a status code.
 */
public enum ErrorKind {
    VALIDATION,
    NOT_FOUND,
    CONFLICT,
    INTERNAL
}
