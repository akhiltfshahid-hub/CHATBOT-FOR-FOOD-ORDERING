package com.college.foodbot.service;

import com.college.foodbot.error.ValidationException;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Coupon handling.
 *
 * <p><b>OOP concept: value object.</b> {@link Discount} is an immutable record,
 * and the service is the only place that knows which codes exist.</p>
 */
public class DiscountService {

    /** An immutable coupon definition. */
    public record Discount(String code, int percent, String description, double minOrder) {
    }

    private final Map<String, Discount> codes = new LinkedHashMap<>();

    public DiscountService() {
        register(new Discount("WELCOME10", 10, "10% off your first order", 0));
        register(new Discount("STUDENT15", 15, "15% student discount", 200));
        register(new Discount("FEAST20", 20, "20% off orders above 600", 600));
    }

    private void register(Discount discount) {
        codes.put(discount.code(), discount);
    }

    public Optional<Discount> lookup(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(codes.get(code.strip().toUpperCase(Locale.ROOT)));
    }

    /**
     * @return the rupee amount to subtract from {@code subtotal}
     * @throws ValidationException when the code is unknown or the basket is too small
     */
    public double amountFor(String code, double subtotal) {
        if (code == null || code.isBlank()) {
            return 0.0;
        }
        Discount discount = lookup(code).orElseThrow(
                () -> new ValidationException("Sorry, '" + code + "' is not a valid coupon code."));
        if (subtotal < discount.minOrder()) {
            throw new ValidationException("Coupon " + discount.code()
                    + " needs a minimum order of " + Math.round(discount.minOrder()) + " rupees.");
        }
        return round(subtotal * discount.percent() / 100.0);
    }

    static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
