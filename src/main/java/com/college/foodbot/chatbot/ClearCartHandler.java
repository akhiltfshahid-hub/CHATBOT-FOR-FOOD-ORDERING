package com.college.foodbot.chatbot;

import java.util.List;

/** Empties the basket in one step. */
public class ClearCartHandler extends BaseHandler {

    @Override
    public Intent intent() {
        return Intent.CLEAR_CART;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        if (session.getCart().isEmpty()) {
            return ChatReply.text("Your cart is already empty.", List.of("Show menu"));
        }
        session.getCart().clear();
        return ChatReply.text("Your cart is now empty. Ready for a fresh start?",
                List.of("Show menu", "Help"));
    }
}
