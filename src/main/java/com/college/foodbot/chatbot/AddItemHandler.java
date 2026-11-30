package com.college.foodbot.chatbot;

import com.college.foodbot.model.MenuItem;
import com.college.foodbot.service.MenuService;

import java.util.List;
import java.util.Optional;

/**
 * Adds a dish mentioned in the message to the session cart.
 *
 * <p>Uses fuzzy menu matching, so "please add 2 paneer tikka" works without a
 * rigid command syntax.</p>
 */
public class AddItemHandler extends BaseHandler {

    private final MenuService menu;

    public AddItemHandler(MenuService menu) {
        this.menu = menu;
    }

    @Override
    public Intent intent() {
        return Intent.ADD_ITEM;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        int quantity = QuantityParser.parse(message);
        Optional<MenuItem> match = menu.findBestMatch(QuantityParser.strip(message));

        if (match.isEmpty()) {
            return ChatReply.text(
                    "I couldn't find that dish on our menu. Try naming it, for example "
                            + "\"add paneer tikka\", or tap an item from the menu.",
                    itemSuggestions(menu.available()));
        }

        MenuItem item = match.get();
        if (!item.isAvailable()) {
            return ChatReply.text(
                    item.getName() + " is sold out right now. Want to try something else?",
                    itemSuggestions(menu.available()));
        }

        session.getCart().add(item, quantity);

        String reply = "Added " + quantity + " x " + item.getName()
                + " (" + money(item.price()) + " each) to your cart.\n\n"
                + cartSummary(session.getCart());

        return ChatReply.text(reply, List.of("View cart", "Checkout", "Show menu"));
    }
}
