package com.college.foodbot.api;

import com.college.foodbot.model.Order;
import com.college.foodbot.model.OrderStatus;

import java.util.List;

/**
 * Compact tracking response for {@code GET /api/orders/{id}/status}.
 *
 * <p>The {@code simulated} flag makes it explicit to the browser that this is
 * a demo lifecycle, not live courier GPS data.</p>
 */
public record OrderStatusView(
        String orderId,
        String status,
        String statusLabel,
        int step,
        int totalSteps,
        List<String> stages,
        boolean simulated,
        String note) {

    public static OrderStatusView from(Order order) {
        return new OrderStatusView(
                order.getId(),
                order.getStatus().name(),
                order.getStatus().label(),
                order.getStatus().step(),
                OrderStatus.trackingSteps().size(),
                OrderStatus.trackingSteps().stream().map(OrderStatus::label).toList(),
                true,
                "Simulated progress for this college demo - not live GPS tracking.");
    }
}
