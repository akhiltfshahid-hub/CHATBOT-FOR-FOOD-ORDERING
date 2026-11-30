package com.college.foodbot.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * The customer's working basket.
 *
 * <p><b>OOP concept: encapsulation.</b> The internal list is private and only
 * ever exposed as an unmodifiable view. Every mutation goes through a method
 * that enforces the business rules (no unavailable items, no zero quantities,
 * duplicate items merged instead of duplicated).</p>
 */
public class Cart {

    private final List<CartLine> lines = new ArrayList<>();

    /** Adds an item, merging with an existing line for the same product. */
    public void add(MenuItem item, int quantity) {
        if (!item.isAvailable()) {
            throw new IllegalStateException(item.getName() + " is currently unavailable");
        }
        Optional<CartLine> existing = find(item.getId());
        if (existing.isPresent()) {
            existing.get().increase(quantity);
        } else {
            lines.add(new CartLine(item, quantity));
        }
    }

    /** Removes an item entirely. @return true when something was removed. */
    public boolean remove(String itemId) {
        return lines.removeIf(line -> line.getItem().getId().equals(itemId));
    }

    /**
     * Sets an absolute quantity. A quantity of zero or less removes the line.
     *
     * @return true when the line still exists afterwards
     */
    public boolean setQuantity(String itemId, int quantity) {
        Optional<CartLine> line = find(itemId);
        if (line.isEmpty()) {
            return false;
        }
        if (quantity <= 0) {
            remove(itemId);
            return false;
        }
        line.get().setQuantity(quantity);
        return true;
    }

    public Optional<CartLine> find(String itemId) {
        return lines.stream()
                .filter(line -> line.getItem().getId().equals(itemId))
                .findFirst();
    }

    public List<CartLine> lines() {
        return Collections.unmodifiableList(lines);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    /** Total number of individual items, counting quantities. */
    public int itemCount() {
        return lines.stream().mapToInt(CartLine::getQuantity).sum();
    }

    public double subtotal() {
        return lines.stream().mapToDouble(CartLine::price).sum();
    }

    public void clear() {
        lines.clear();
    }

    /** Snapshot of the lines, safe to hand to an {@link Order}. */
    public List<CartLine> snapshot() {
        return lines.stream().map(CartLine::copy).toList();
    }
}
