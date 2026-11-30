package com.college.foodbot.api;

/** Body of {@code POST /api/orders/{id}/status} for simulated progression. */
public record StatusUpdateRequest(String status) {
}
