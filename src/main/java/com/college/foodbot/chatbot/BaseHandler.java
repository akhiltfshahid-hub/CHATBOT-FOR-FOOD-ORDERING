package com.college.foodbot.chatbot;

import com.college.foodbot.model.Cart;
import com.college.foodbot.model.MenuItem;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Shared formatting helpers for handlers.
 *
 * <p><b>OOP concept: inheritance + code reuse.</b> Concrete handlers extend this
 * class to inherit money, date and cart formatting instead of duplicating it,
 * while still implementing the {@link IntentHandler} interface.</p>
 */
abstract class BaseHandler implements IntentHandler {

    protected static final List<String> DEFAULT_SUGGESTIONS =
            List.of("Show menu", "Show biryani", "Recommend vegetarian food",
                    "View cart", "Order history", "Help");

    protected String money(double value) {
        return ChatText.money(value);
    }

    protected String dateTime(LocalDateTime value) {
        return ChatText.dateTime(value);
    }

    protected String cartSummary(Cart cart) {
        return ChatText.cartSummary(cart);
    }

    /** Quick-reply chips that add the first few available dishes. */
    protected List<String> itemSuggestions(List<MenuItem> items) {
        return items.stream()
                .filter(MenuItem::isAvailable)
                .limit(4)
                .map(item -> "Add " + item.getName())
                .toList();
    }

    protected List<String> cartSuggestions(Cart cart) {
        return cart.lines().stream()
                .limit(4)
                .map(line -> "Remove " + line.getItem().getName())
                .toList();
    }
}
