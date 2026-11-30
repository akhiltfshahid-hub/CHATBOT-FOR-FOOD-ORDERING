package com.college.foodbot.api;

import java.util.List;

/**
 * Chat reply plus the state the UI needs to redraw.
 *
 * <p>{@code items} is populated for menu/search/recommendation replies,
 * {@code order} for a placed or tracked order, and {@code orders} for history.</p>
 */
public record ChatResponse(
        String reply,
        List<String> suggestions,
        CartView cart,
        List<MenuItemView> items,
        OrderView order,
        List<OrderView> orders) {
}
