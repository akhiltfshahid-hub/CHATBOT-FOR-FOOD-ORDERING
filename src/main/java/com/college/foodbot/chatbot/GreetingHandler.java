package com.college.foodbot.chatbot;

/** Welcomes the customer and suggests a starting point. */
public class GreetingHandler extends BaseHandler {

    @Override
    public Intent intent() {
        return Intent.GREETING;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        return ChatReply.text(
                "Hey! I'm your food ordering assistant. I can show the menu, build your cart, "
                        + "apply a coupon and place an order.\n\nWhat are you craving today?",
                DEFAULT_SUGGESTIONS);
    }
}
