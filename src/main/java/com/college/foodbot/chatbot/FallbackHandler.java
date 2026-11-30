package com.college.foodbot.chatbot;

/** Graceful recovery when no rule matched. */
public class FallbackHandler extends BaseHandler {

    @Override
    public Intent intent() {
        return Intent.FALLBACK;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        return ChatReply.text(
                "I'm not sure I caught that. You can ask me to show the menu, add a dish, "
                        + "view your cart, apply a coupon, check out, or track an order.",
                DEFAULT_SUGGESTIONS);
    }
}
