package com.college.foodbot.service;

import com.college.foodbot.error.ConflictException;
import com.college.foodbot.error.NotFoundException;
import com.college.foodbot.error.ValidationException;
import com.college.foodbot.model.Cart;
import com.college.foodbot.model.Customer;
import com.college.foodbot.model.Order;
import com.college.foodbot.model.OrderStatus;
import com.college.foodbot.repository.OrderRepository;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Checkout and order lifecycle rules.
 *
 * <p><b>OOP concept: dependency injection through interfaces.</b> The service
 * needs only an {@link OrderRepository}; it has no idea that orders are stored
 * in JSON.</p>
 */
public class OrderService {

    /** Canonical id shape: ORD-YYYYMMDD-NNNN. */
    private static final Pattern ORDER_ID = Pattern.compile("ORD-\\d{8}-\\d{4}");

    private final OrderRepository orders;
    private final DiscountService discounts;
    private final OrderIdGenerator ids;

    public OrderService(OrderRepository orders, DiscountService discounts) {
        this.orders = orders;
        this.discounts = discounts;
        this.ids = new OrderIdGenerator(orders.findAll().size() + 1);
    }

    public static boolean isValidOrderId(String id) {
        return id != null && ORDER_ID.matcher(id).matches();
    }

    /**
     * Freezes the cart into an order, persists it and empties the cart.
     *
     * @param discountCode optional coupon, may be {@code null}
     */
    public synchronized Order place(Cart cart, Customer customer, String discountCode) {
        return place(cart, customer, discountCode, "");
    }

    public synchronized Order place(Cart cart, Customer customer, String discountCode, String sessionId) {
        if (cart == null || cart.isEmpty()) {
            throw new ValidationException("Your cart is empty, so there is nothing to order yet.");
        }
        if (customer == null) {
            throw new ValidationException("Customer details are required to place an order.");
        }
        double subtotal = DiscountService.round(cart.subtotal());
        double discount = discounts.amountFor(discountCode, subtotal);

        Order order = Order.place(nextId(), customer, cart.snapshot(), discount, sessionId);
        orders.save(order);
        cart.clear();
        return order;
    }

    /** @throws ValidationException when the id is malformed; 404 otherwise. */
    public Order require(String id) {
        if (!isValidOrderId(id)) {
            throw new ValidationException("Invalid order id '" + id + "'. Expected ORD-YYYYMMDD-NNNN.");
        }
        return orders.findById(id)
                .orElseThrow(() -> new NotFoundException("No order found with id " + id));
    }

    public synchronized Order advance(String id) {
        Order order = require(id);
        try {
            order.advance();
        } catch (IllegalStateException e) {
            throw new ConflictException(e.getMessage());
        }
        orders.save(order);
        return order;
    }

    /** Explicit status change for the simulated tracking controls. */
    public synchronized Order setStatus(String id, OrderStatus status) {
        Order order = require(id);
        try {
            order.setStatus(status);
        } catch (IllegalStateException e) {
            throw new ConflictException(e.getMessage());
        }
        orders.save(order);
        return order;
    }

    public synchronized Order cancel(String id) {
        Order order = require(id);
        try {
            order.cancel();
        } catch (IllegalStateException e) {
            throw new ConflictException(e.getMessage());
        }
        orders.save(order);
        return order;
    }

    /** All orders, newest first (used by the demo order-history screen). */
    public List<Order> all() {
        return orders.findAll();
    }

    public List<Order> historyForSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ValidationException("sessionId is required for order history.");
        }
        return orders.findBySessionId(sessionId);
    }

    public List<Order> historyFor(String phone) {
        if (phone == null || phone.replaceAll("[^0-9]", "").length() < 10) {
            throw new ValidationException("A valid 10-digit phone number is required.");
        }
        return orders.findByCustomerPhone(phone);
    }

    /** Guarantees uniqueness even if the process restarted with existing orders. */
    private String nextId() {
        String candidate;
        do {
            candidate = ids.next();
        } while (orders.findById(candidate).isPresent());
        return candidate;
    }
}
