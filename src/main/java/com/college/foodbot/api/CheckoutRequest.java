package com.college.foodbot.api;

/** Direct REST checkout payload (the chatbot flow is the primary path). */
public record CheckoutRequest(
        String sessionId,
        String name,
        String phone,
        String address,
        String discountCode) {
}
