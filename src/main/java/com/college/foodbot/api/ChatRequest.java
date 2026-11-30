package com.college.foodbot.api;

/** Incoming chat message. */
public record ChatRequest(String sessionId, String message) {
}
