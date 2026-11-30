package com.college.foodbot.repository;

import com.college.foodbot.model.Order;

import java.util.List;
import java.util.Optional;

/**
 * Read/write contract for placed orders.
 *
 * <p><b>OOP concept: interface.</b> The service layer only needs these
 * operations; how they are stored is an implementation detail.</p>
 */
public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(String id);

    List<Order> findAll();

    List<Order> findByCustomerPhone(String phone);

    List<Order> findBySessionId(String sessionId);
}
