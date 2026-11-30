package com.college.foodbot.api;

/** Add-to-cart or update-quantity payload. */
public record CartMutation(String sessionId, String itemId, int quantity) {
}
