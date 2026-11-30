package com.college.foodbot.repository;

import com.college.foodbot.model.Order;
import com.fasterxml.jackson.core.type.TypeReference;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * JSON-file implementation of {@link OrderRepository}.
 *
 * <p>Orders are kept in memory and flushed to {@code orders.json} on every
 * change. The list is private and returned newest-first as a copy.</p>
 */
public class JsonOrderRepository implements OrderRepository {

    private static final TypeReference<List<Order>> ORDER_TYPE = new TypeReference<>() {
    };

    private final Path file;
    private final List<Order> orders = new ArrayList<>();

    public JsonOrderRepository(Path dataDir) {
        this.file = dataDir.resolve("orders.json");
        List<Order> loaded = JsonSupport.read(file, ORDER_TYPE);
        if (loaded != null) {
            orders.addAll(loaded);
        }
    }

    @Override
    public synchronized Order save(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order must not be null");
        }
        orders.removeIf(existing -> existing.getId().equals(order.getId()));
        orders.add(order);
        JsonSupport.write(file, orders, ORDER_TYPE);
        return order;
    }

    @Override
    public synchronized Optional<Order> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return orders.stream().filter(order -> order.getId().equals(id)).findFirst();
    }

    @Override
    public synchronized List<Order> findAll() {
        return orders.stream()
                .sorted(Comparator.comparing(Order::getPlacedAt).reversed())
                .toList();
    }

    @Override
    public synchronized List<Order> findByCustomerPhone(String phone) {
        String digits = phone == null ? "" : phone.replaceAll("[^0-9]", "");
        return orders.stream()
                .filter(order -> order.getCustomer().getPhone().equals(digits))
                .sorted(Comparator.comparing(Order::getPlacedAt).reversed())
                .toList();
    }

    @Override
    public synchronized List<Order> findBySessionId(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return List.of();
        }
        return orders.stream()
                .filter(order -> sessionId.equals(order.getSessionId()))
                .sorted(Comparator.comparing(Order::getPlacedAt).reversed())
                .toList();
    }
}
