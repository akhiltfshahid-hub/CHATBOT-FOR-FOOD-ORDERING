package com.college.foodbot.chatbot;

import com.college.foodbot.model.Cart;
import com.college.foodbot.model.CartLine;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Chat message formatting shared by handlers and the checkout flow.
 *
 * <p><b>OOP concept: single responsibility + reuse.</b> Keeping presentation
 * text here means money and dates are formatted identically everywhere.</p>
 */
final class ChatText {

    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH);

    private ChatText() {
    }

    static String money(double value) {
        return String.format(Locale.forLanguageTag("en-IN"), "\u20B9%.2f", value);
    }

    static String dateTime(LocalDateTime value) {
        return value == null ? "-" : value.format(WHEN);
    }

    /** Multi-line basket summary used by several replies. */
    static String cartSummary(Cart cart) {
        if (cart == null || cart.isEmpty()) {
            return "Your cart is empty.";
        }
        StringBuilder text = new StringBuilder("Your cart:\n");
        for (CartLine line : cart.lines()) {
            text.append("\u2022 ")
                    .append(line.getQuantity())
                    .append(" x ")
                    .append(line.getItem().getName())
                    .append(" \u2014 ")
                    .append(money(line.price()))
                    .append('\n');
        }
        text.append("Subtotal: ").append(money(cart.subtotal()));
        return text.toString();
    }
}
