package com.college.foodbot.service;

import com.college.foodbot.error.ValidationException;
import com.college.foodbot.model.Cart;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps one {@link Cart} per chat session.
 *
 * <p><b>OOP concept: encapsulation.</b> The session-to-cart map is private and
 * concurrent, so parallel browser tabs cannot corrupt each other's baskets.</p>
 */
public class CartService {

    private final Map<String, Cart> carts = new ConcurrentHashMap<>();

    public Cart cartFor(String sessionId) {
        return carts.computeIfAbsent(requireSession(sessionId), key -> new Cart());
    }

    public Optional<Cart> peek(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(carts.get(sessionId.strip()));
    }

    public void clear(String sessionId) {
        if (sessionId != null) {
            carts.remove(sessionId.strip());
        }
    }

    private static String requireSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ValidationException("A sessionId is required");
        }
        return sessionId.strip();
    }
}
