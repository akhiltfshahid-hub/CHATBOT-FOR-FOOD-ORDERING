package com.college.foodbot.chatbot;

import com.college.foodbot.model.CartLine;
import com.college.foodbot.model.MenuItem;
import com.college.foodbot.service.MenuService;

import java.util.List;
import java.util.Optional;

/** Removes one line, or reduces its quantity when a number is given. */
public class RemoveItemHandler extends BaseHandler {

    private final MenuService menu;

    public RemoveItemHandler(MenuService menu) {
        this.menu = menu;
    }

    @Override
    public Intent intent() {
        return Intent.REMOVE_ITEM;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        if (session.getCart().isEmpty()) {
            return ChatReply.text("Your cart is already empty.", List.of("Show menu"));
        }

        Optional<MenuItem> match = menu.findBestMatch(QuantityParser.strip(message));
        if (match.isEmpty()) {
            return ChatReply.text(
                    "Which item should I remove?",
                    cartSuggestions(session.getCart()));
        }

        String itemId = match.get().getId();
        Optional<CartLine> line = session.getCart().find(itemId);
        if (line.isEmpty()) {
            return ChatReply.text(
                    match.get().getName() + " isn't in your cart.\n\n" + cartSummary(session.getCart()),
                    cartSuggestions(session.getCart()));
        }

        int quantity = QuantityParser.parse(message);
        if (quantity > 1) {
            session.getCart().setQuantity(itemId, line.get().getQuantity() - quantity);
        } else {
            session.getCart().remove(itemId);
        }

        return ChatReply.text(
                "Done. Here's your updated cart:\n\n" + cartSummary(session.getCart()),
                List.of("View cart", "Checkout", "Show menu"));
    }
}
