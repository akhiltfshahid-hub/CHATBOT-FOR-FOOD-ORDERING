package com.college.foodbot.model;

import com.college.foodbot.interfaces.Priced;

import java.util.Objects;

/**
 * One menu item plus the quantity the customer wants.
 *
 * <p><b>OOP concepts: encapsulation + polymorphism.</b> The quantity is private
 * and can only change through validated methods. {@link #price()} delegates to
 * the item's own {@code price()}, so a cart line prices a dish, a drink or a
 * combo correctly without any {@code instanceof} checks.</p>
 */
public final class CartLine implements Priced {

    private final MenuItem item;
    private int quantity;

    public CartLine(MenuItem item, int quantity) {
        this.item = Objects.requireNonNull(item, "item");
        setQuantity(quantity);
    }

    public MenuItem getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    /** Quantity is always at least 1; removing is done at cart level. */
    public void setQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        this.quantity = quantity;
    }

    public void increase(int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException("Increase amount must be positive");
        }
        this.quantity += amount;
    }

    public boolean decrease(int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException("Decrease amount must be positive");
        }
        int updated = quantity - amount;
        if (updated < 1) {
            return false;
        }
        this.quantity = updated;
        return true;
    }

    /** Independent copy, used when a cart is frozen into an order. */
    public CartLine copy() {
        return new CartLine(item, quantity);
    }

    /**
     * <b>Polymorphism:</b> the unit price comes from whichever subclass of
     * {@link MenuItem} this line holds.
     */
    @Override
    public double price() {
        return item.price() * quantity;
    }

    @Override
    public String toString() {
        return quantity + " x " + item.getName() + " = " + formattedPrice();
    }
}
