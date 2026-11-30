package com.college.foodbot.chatbot;

import java.util.List;

/** Polite sign-off. */
public class ThanksHandler extends BaseHandler {

    @Override
    public Intent intent() {
        return Intent.THANKS;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        return ChatReply.text("Happy to help! Enjoy your meal.",
                List.of("Show menu", "View cart", "Help"));
    }
}
