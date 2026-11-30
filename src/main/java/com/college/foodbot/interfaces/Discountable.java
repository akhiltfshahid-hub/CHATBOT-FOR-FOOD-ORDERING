package com.college.foodbot.interfaces;

/**
 * A type that can reduce an amount by a percentage.
 *
 * <p><b>OOP concept: interface with a default method.</b> {@code ComboMeal}
 * implements this to advertise its bundle discount, while the calculation
 * itself is written once here.</p>
 */
public interface Discountable {

    /** @return discount percentage in the range 0-100. */
    double discountPercent();

    /** Applies this discount to {@code amount} and returns the reduced value. */
    default double applyDiscountTo(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        double percent = Math.clamp(discountPercent(), 0.0, 100.0);
        return amount - (amount * percent / 100.0);
    }
}
