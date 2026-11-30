package com.college.foodbot.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;

/**
 * A placed, immutable-in-content order.
 *
 * <p><b>OOP concept: encapsulation + controlled state change.</b> The contents
 * are fixed at checkout, and the only mutable field - {@link #status} - can only
 * move forward through {@link #advance()} or be ended with {@link #cancel()}.
 * There is no setter, so illegal transitions are impossible from outside.</p>
 */
public class Order {

    private final String id;
    private final Customer customer;
    private final List<OrderLine> lines;
    private final LocalDateTime placedAt;
    private final double discountAmount;
    private final String sessionId;

    private OrderStatus status;

    /** Original constructor kept so legacy JSON and existing tests keep working. */
    public Order(String id, Customer customer, List<OrderLine> lines, LocalDateTime placedAt,
                 double discountAmount, OrderStatus status) {
        this(id, customer, lines, placedAt, discountAmount, status, "");
    }

    @JsonCreator
    public Order(
            @JsonProperty("id") String id,
            @JsonProperty("customer") Customer customer,
            @JsonProperty("lines") List<OrderLine> lines,
            @JsonProperty("placedAt") LocalDateTime placedAt,
            @JsonProperty("discountAmount") double discountAmount,
            @JsonProperty("status") OrderStatus status,
            @JsonProperty("sessionId") String sessionId) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Order id must not be blank");
        }
        if (customer == null) {
            throw new IllegalArgumentException("customer is required");
        }
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one line");
        }
        if (discountAmount < 0) {
            throw new IllegalArgumentException("Discount cannot be negative");
        }
        this.id = id;
        this.customer = customer;
        this.lines = List.copyOf(lines);
        this.placedAt = placedAt == null ? LocalDateTime.now() : placedAt;
        this.discountAmount = discountAmount;
        this.status = status == null ? OrderStatus.PLACED : status;
        this.sessionId = sessionId == null ? "" : sessionId;
    }

    /** Convenience factory used by the checkout flow. */
    public static Order place(String id, Customer customer, List<CartLine> cartLines, double discountAmount) {
        return place(id, customer, cartLines, discountAmount, "");
    }

    public static Order place(String id, Customer customer, List<CartLine> cartLines,
                              double discountAmount, String sessionId) {
        List<OrderLine> orderLines = cartLines.stream().map(OrderLine::from).toList();
        return new Order(id, customer, orderLines, LocalDateTime.now(),
                discountAmount, OrderStatus.PLACED, sessionId);
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getSessionId() {
        return sessionId;
    }

    public double subtotal() {
        return lines.stream().mapToDouble(OrderLine::price).sum();
    }

    /** Never negative, even if a discount exceeds the subtotal. */
    public double total() {
        return Math.max(0.0, subtotal() - discountAmount);
    }

    public int itemCount() {
        return lines.stream().mapToInt(OrderLine::quantity).sum();
    }

    /** Moves the order one step forward. @throws IllegalStateException if terminal. */
    public OrderStatus advance() {
        OrderStatus next = status.next()
                .orElseThrow(() -> new IllegalStateException("Order " + id + " is already " + status));
        this.status = next;
        return next;
    }

    /**
     * Moves directly to a requested status for the demo tracking controls.
     * Backwards jumps and terminal states are rejected.
     */
    public OrderStatus setStatus(OrderStatus target) {
        if (target == null) {
            throw new IllegalArgumentException("Status is required");
        }
        if (target == OrderStatus.CANCELLED) {
            cancel();
            return status;
        }
        if (target == status) {
            return status;
        }
        if (!status.isBefore(target)) {
            throw new IllegalStateException("Cannot move order " + id + " from " + status + " to " + target);
        }
        this.status = target;
        return status;
    }

    /** Cancels the order unless it is already delivered or cancelled. */
    public void cancel() {
        if (status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order " + id + " cannot be cancelled from " + status);
        }
        this.status = OrderStatus.CANCELLED;
    }

    public boolean isActive() {
        return status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED;
    }
}
