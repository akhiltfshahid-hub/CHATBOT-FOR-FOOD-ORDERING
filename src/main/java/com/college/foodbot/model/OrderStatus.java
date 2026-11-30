package com.college.foodbot.model;

import java.util.List;
import java.util.Optional;

/**
 * Lifecycle of an order.
 *
 * <p><b>OOP concept: polymorphism through enums.</b> Each constant knows its own
 * display label, timeline position and next legal step, so {@link Order} never
 * needs a chain of {@code if} statements to move an order forward.</p>
 *
 * <p>These five states are a <em>simulation</em> for a college project. Real
 * GPS-based courier tracking is not implemented.</p>
 */
public enum OrderStatus {

    PLACED("Order placed"),
    RESTAURANT_CONFIRMED("Restaurant confirmed"),
    PREPARING("Being prepared"),
    OUT_FOR_DELIVERY("Out for delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** The five visible steps of the demo tracking timeline (cancellation excluded). */
    public static List<OrderStatus> trackingSteps() {
        return List.of(PLACED, RESTAURANT_CONFIRMED, PREPARING, OUT_FOR_DELIVERY, DELIVERED);
    }

    /** 1-5 for the progress bar, or 0 when the order was cancelled. */
    public int step() {
        return switch (this) {
            case PLACED -> 1;
            case RESTAURANT_CONFIRMED -> 2;
            case PREPARING -> 3;
            case OUT_FOR_DELIVERY -> 4;
            case DELIVERED -> 5;
            case CANCELLED -> 0;
        };
    }

    /** @return the next status, or empty when this is a terminal state. */
    public Optional<OrderStatus> next() {
        return switch (this) {
            case PLACED -> Optional.of(RESTAURANT_CONFIRMED);
            case RESTAURANT_CONFIRMED -> Optional.of(PREPARING);
            case PREPARING -> Optional.of(OUT_FOR_DELIVERY);
            case OUT_FOR_DELIVERY -> Optional.of(DELIVERED);
            case DELIVERED, CANCELLED -> Optional.empty();
        };
    }

    public boolean isTerminal() {
        return next().isEmpty();
    }

    /** True when {@code other} comes later in the simulated lifecycle. */
    public boolean isBefore(OrderStatus other) {
        return this != CANCELLED && other != CANCELLED && ordinal() < other.ordinal();
    }
}
