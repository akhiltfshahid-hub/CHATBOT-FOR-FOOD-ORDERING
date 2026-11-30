package com.college.foodbot.api;

import com.college.foodbot.model.Cart;
import com.college.foodbot.model.CartLine;

import java.util.List;

/** The basket as the browser sees it. */
public record CartView(
        List<Line> lines,
        int itemCount,
        double subtotal,
        String discountCode) {

    public record Line(String itemId, String name, int quantity, double unitPrice, double lineTotal) {
    }

    public static CartView from(Cart cart, String discountCode) {
        List<Line> lines = cart.lines().stream()
                .map(CartView::toLine)
                .toList();
        return new CartView(
                lines,
                cart.itemCount(),
                Numbers.round(cart.subtotal()),
                discountCode);
    }

    private static Line toLine(CartLine line) {
        return new Line(
                line.getItem().getId(),
                line.getItem().getName(),
                line.getQuantity(),
                Numbers.round(line.getItem().price()),
                Numbers.round(line.price()));
    }
}
