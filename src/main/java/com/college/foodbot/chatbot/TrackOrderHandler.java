package com.college.foodbot.chatbot;

import com.college.foodbot.error.NotFoundException;
import com.college.foodbot.model.Order;
import com.college.foodbot.service.OrderService;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Looks up an order by its id and reports the current status. */
public class TrackOrderHandler extends BaseHandler {

    private static final Pattern ORDER_ID = Pattern.compile("(?i)\\bORD-\\d{8}-\\d{4}\\b");

    private final OrderService orders;

    public TrackOrderHandler(OrderService orders) {
        this.orders = orders;
    }

    @Override
    public Intent intent() {
        return Intent.TRACK_ORDER;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        Matcher matcher = ORDER_ID.matcher(message);
        String orderId = matcher.find() ? matcher.group().toUpperCase() : session.getLastOrderId();

        if (orderId == null) {
            return ChatReply.text(
                    "Sure \u2014 what's your order ID? It looks like ORD-20261126-0001 "
                            + "and you'll find it in your confirmation message.",
                    List.of("Show menu", "Help"));
        }

        try {
            Order order = orders.require(orderId);
            String reply = "Order " + order.getId() + "\n"
                    + "Status: " + order.getStatus().label()
                    + " (step " + order.getStatus().step() + " of 5)\n"
                    + "Placed: " + dateTime(order.getPlacedAt()) + "\n"
                    + "Items: " + order.itemCount() + "\n"
                    + "Total: " + money(order.total())
                    + "\n\nThis is simulated progress for the project, not live GPS tracking.";
            return ChatReply.withOrder(reply, List.of("Order history", "Show menu", "Help"), order);
        } catch (NotFoundException e) {
            return ChatReply.text(
                    "I couldn't find an order with ID " + orderId
                            + ". Please double-check it and try again.",
                    List.of("Show menu", "Help"));
        }
    }
}
