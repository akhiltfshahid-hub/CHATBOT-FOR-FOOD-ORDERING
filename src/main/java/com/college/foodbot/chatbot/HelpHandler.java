package com.college.foodbot.chatbot;

import java.util.List;

/** Explains every supported command and the demo tracking caveat. */
public class HelpHandler extends BaseHandler {

    @Override
    public Intent intent() {
        return Intent.HELP;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        String help = """
                Here's everything I can do:
                • Browse — "show menu", "show biryani"
                • Suggest — "recommend vegetarian food"
                • Add — "add two chicken biryanis"
                • Change cart — "remove pizza", "view cart", "calculate total", "clear cart"
                • Coupons — "apply coupon WELCOME10"
                • Pay — "checkout"
                • Orders — "track ORD-20261126-0001", "show order history"

                Coupons: WELCOME10 (10%), STUDENT15 (15% over ₹200), FEAST20 (20% over ₹600).
                Tracking is a 5-stage simulation for this project, not live GPS courier data.""";
        return ChatReply.text(help, List.of(
                "Show menu", "Show biryani", "Recommend vegetarian food",
                "View cart", "Order history", "Help"));
    }
}
