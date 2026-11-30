package com.college.foodbot.chatbot;

import com.college.foodbot.error.ValidationException;
import com.college.foodbot.service.DiscountService;

import java.util.List;

/** Shows the current basket and, when asked, the final payable total. */
public class ViewCartHandler extends BaseHandler {

    private final DiscountService discounts;

    public ViewCartHandler(DiscountService discounts) {
        this.discounts = discounts;
    }

    @Override
    public Intent intent() {
        return Intent.VIEW_CART;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        if (session.getCart().isEmpty()) {
            return ChatReply.text("Your cart is empty. Want to see the menu?",
                    List.of("Show menu", "Help"));
        }

        double subtotal = session.getCart().subtotal();
        StringBuilder reply = new StringBuilder(cartSummary(session.getCart()));

        String code = session.getDiscountCode();
        double discount = 0;
        if (code != null) {
            try {
                discount = discounts.amountFor(code, subtotal);
                reply.append("\nCoupon ").append(code).append(": -").append(money(discount));
            } catch (ValidationException e) {
                reply.append("\nCoupon ").append(code)
                        .append(" cannot be applied yet (minimum order not reached).");
            }
        }
        reply.append("\nTotal payable: ").append(money(Math.max(0.0, subtotal - discount)));

        return ChatReply.text(reply.toString(),
                List.of("Checkout", "Show menu", "Clear cart"));
    }
}
