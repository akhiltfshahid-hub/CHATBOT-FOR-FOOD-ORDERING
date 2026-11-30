package com.college.foodbot.api;

/** Uniform error body. */
public record ApiError(String error, String message) {
}
