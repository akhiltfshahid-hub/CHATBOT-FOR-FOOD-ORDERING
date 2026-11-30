package com.college.foodbot.chatbot;

import com.college.foodbot.model.MenuItem;
import com.college.foodbot.model.Order;

import java.util.List;

/**
 * What the chatbot sends back.
 *
 * <p><b>OOP concept: immutable value object.</b> A record keeps the response
 * data fixed; factories express the shapes a reply can take (plain text, a menu
 * listing, a placed order, or an order-history list).</p>
 */
public record ChatReply(String message, List<String> suggestions, List<MenuItem> items,
                        Order order, List<Order> orders) {

    public ChatReply {
        suggestions = suggestions == null ? List.of() : List.copyOf(suggestions);
        items = items == null ? null : List.copyOf(items);
        orders = orders == null ? null : List.copyOf(orders);
    }

    public static ChatReply text(String message) {
        return new ChatReply(message, List.of(), null, null, null);
    }

    public static ChatReply text(String message, List<String> suggestions) {
        return new ChatReply(message, suggestions, null, null, null);
    }

    public static ChatReply withItems(String message, List<String> suggestions, List<MenuItem> items) {
        return new ChatReply(message, suggestions, items, null, null);
    }

    public static ChatReply withOrder(String message, List<String> suggestions, Order order) {
        return new ChatReply(message, suggestions, null, order, null);
    }

    public static ChatReply withOrders(String message, List<String> suggestions, List<Order> orders) {
        return new ChatReply(message, suggestions, null, null, orders);
    }
}
