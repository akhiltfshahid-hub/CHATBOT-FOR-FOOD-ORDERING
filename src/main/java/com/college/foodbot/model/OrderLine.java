package com.college.foodbot.model;

import com.college.foodbot.interfaces.Priced;

/**
 * A frozen line inside a placed order.
 *
 * <p><b>OOP concepts: Java 21 record + interface implementation.</b> The record
 * gives immutability for free (encapsulation of a value), while
 * {@link Priced} keeps it interchangeable with any other priced object.</p>
 *
 * <p>The unit price is copied at checkout time, so later menu price changes
 * never rewrite history.</p>
 */
public record OrderLine(String itemId, String name, int quantity, double unitPrice) implements Priced {

    public OrderLine {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("itemId must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative");
        }
    }

    /** Builds an order line from a live cart line, capturing the current price. */
    public static OrderLine from(CartLine cartLine) {
        MenuItem item = cartLine.getItem();
        return new OrderLine(item.getId(), item.getName(), cartLine.getQuantity(), item.price());
    }

    @Override
    public double price() {
        return unitPrice * quantity;
    }
}
