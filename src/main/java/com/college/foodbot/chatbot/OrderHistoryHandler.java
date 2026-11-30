package com.college.foodbot.chatbot;

import com.college.foodbot.model.Order;
import com.college.foodbot.service.OrderService;

import java.util.List;

/** Lists the customer's previous orders from the JSON-backed order store. */
public class OrderHistoryHandler extends BaseHandler {

    private final OrderService orders;

    public OrderHistoryHandler(OrderService orders) {
        this.orders = orders;
    }

    @Override
    public Intent intent() {
        return Intent.ORDER_HISTORY;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        List<Order> history = orders.historyForSession(session.getId());
        if (history.isEmpty() && session.getLastOrderId() != null) {
            // Older sessions may predate session ids on orders.
            history = orders.historyFor(orders.require(session.getLastOrderId())
                    .getCustomer().getPhone());
        }
        if (history.isEmpty()) {
            return ChatReply.text("You don't have any orders yet. Add something tasty and check out!",
                    List.of("Show menu", "Help"));
        }

        StringBuilder reply = new StringBuilder("You've placed " + history.size()
                + " order" + (history.size() == 1 ? "" : "s") + ":\n");
        for (Order order : history) {
            reply.append("\n").append(order.getId())
                    .append(" · ").append(dateTime(order.getPlacedAt()))
                    .append(" · ").append(order.getStatus().label())
                    .append(" · ").append(money(order.total()));
        }
        reply.append("\n\nAsk \"track <order id>\" for the simulated progress timeline.");
        return ChatReply.withOrders(reply.toString(),
                List.of("Track order", "Show menu", "Help"), history);
    }
}
