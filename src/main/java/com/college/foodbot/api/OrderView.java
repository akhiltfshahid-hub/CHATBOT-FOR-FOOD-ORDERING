package com.college.foodbot.api;

import com.college.foodbot.model.Order;
import com.college.foodbot.model.OrderLine;
import com.college.foodbot.model.OrderStatus;

import java.util.List;

/** A placed order as the browser sees it. */
public record OrderView(
        String id,
        String customerName,
        String phone,
        String address,
        String status,
        String statusLabel,
        int step,
        int totalSteps,
        boolean simulated,
        String sessionId,
        double subtotal,
        double discount,
        double total,
        int itemCount,
        String placedAt,
        List<Line> lines) {

    public record Line(String itemId, String name, int quantity, double unitPrice, double lineTotal) {
    }

    public static OrderView from(Order order) {
        List<Line> lines = order.getLines().stream()
                .map(OrderView::toLine)
                .toList();
        return new OrderView(
                order.getId(),
                order.getCustomer().getName(),
                order.getCustomer().getPhone(),
                order.getCustomer().getAddress(),
                order.getStatus().name(),
                order.getStatus().label(),
                order.getStatus().step(),
                OrderStatus.trackingSteps().size(),
                true,
                order.getSessionId(),
                Numbers.round(order.subtotal()),
                Numbers.round(order.getDiscountAmount()),
                Numbers.round(order.total()),
                order.itemCount(),
                order.getPlacedAt().toString(),
                lines);
    }

    private static Line toLine(OrderLine line) {
        return new Line(
                line.itemId(),
                line.name(),
                line.quantity(),
                Numbers.round(line.unitPrice()),
                Numbers.round(line.price()));
    }
}
