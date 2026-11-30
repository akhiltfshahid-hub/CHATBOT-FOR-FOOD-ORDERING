package com.college.foodbot.chatbot;

import com.college.foodbot.error.AppException;
import com.college.foodbot.error.ValidationException;
import com.college.foodbot.model.Customer;
import com.college.foodbot.model.Order;
import com.college.foodbot.service.DiscountService;
import com.college.foodbot.service.OrderService;

import java.util.List;
import java.util.regex.Pattern;

/**
 * The multi-turn checkout conversation: name, phone, address, confirm.
 *
 * <p><b>OOP concepts: state machine + separation of concerns.</b> The engine
 * delegates here whenever a session is mid-checkout, so intent matching never
 * mistakes "Asha" or "12 MG Road" for a command.</p>
 */
public class CheckoutFlow {

    private static final Pattern YES =
            Pattern.compile("^(yes|y|yeah|yep|confirm|ok|okay|sure|place it|do it)\\b");
    private static final Pattern NO =
            Pattern.compile("^(no|n|nope|cancel|stop)\\b");
    private static final Pattern CANCEL =
            Pattern.compile("^(cancel|stop|quit|abort)$");

    private final OrderService orders;
    private final DiscountService discounts;

    public CheckoutFlow(OrderService orders, DiscountService discounts) {
        this.orders = orders;
        this.discounts = discounts;
    }

    public boolean isActive(ChatSession session) {
        return session.getStage() != CheckoutStage.NONE;
    }

    /** Begins the flow, or explains why it cannot start. */
    public ChatReply start(ChatSession session) {
        if (session.getCart().isEmpty()) {
            return ChatReply.text(
                    "Your cart is empty \u2014 add something tasty first, then we can check out.",
                    List.of("Show menu", "Help"));
        }
        session.resetCheckout();
        session.setStage(CheckoutStage.NAME);

        String couponNote = session.getDiscountCode() == null
                ? ""
                : " Coupon " + session.getDiscountCode() + " will be applied.";
        return ChatReply.text(
                "Let's get this order placed." + couponNote + "\n\nWhat's your full name?",
                List.of());
    }

    public ChatReply handle(ChatSession session, String message) {
        String input = message == null ? "" : message.strip();

        if (CANCEL.matcher(input.toLowerCase()).matches()) {
            session.resetCheckout();
            return ChatReply.text("Checkout cancelled \u2014 your cart is saved.",
                    List.of("View cart", "Checkout"));
        }

        return switch (session.getStage()) {
            case NAME -> handleName(session, input);
            case PHONE -> handlePhone(session, input);
            case ADDRESS -> handleAddress(session, input);
            case CONFIRM -> handleConfirm(session, input);
            case NONE -> ChatReply.text("Your cart is empty.", List.of("Show menu"));
        };
    }

    private ChatReply handleName(ChatSession session, String input) {
        if (input.length() < 2) {
            return ChatReply.text("Please tell me your name so I can put it on the order.");
        }
        session.setDraftName(input);
        session.setStage(CheckoutStage.PHONE);
        return ChatReply.text("Thanks, " + input + ". What's your 10-digit phone number?");
    }

    private ChatReply handlePhone(ChatSession session, String input) {
        String digits = input.replaceAll("[^0-9]", "");
        if (digits.length() < 10) {
            return ChatReply.text("That doesn't look like a phone number. Please enter 10 digits.");
        }
        session.setDraftPhone(digits);
        session.setStage(CheckoutStage.ADDRESS);
        return ChatReply.text("Got it. What's the delivery address?");
    }

    private ChatReply handleAddress(ChatSession session, String input) {
        if (input.length() < 8) {
            return ChatReply.text("Please give me a fuller address (at least 8 characters).");
        }
        session.setDraftAddress(input);
        session.setStage(CheckoutStage.CONFIRM);
        return ChatReply.text(confirmationSummary(session));
    }

    private ChatReply handleConfirm(ChatSession session, String input) {
        String lower = input.toLowerCase();

        if (YES.matcher(lower).find()) {
            return placeOrder(session);
        }
        if (NO.matcher(lower).find()) {
            session.resetCheckout();
            return ChatReply.text("No problem \u2014 checkout cancelled and your cart is saved.",
                    List.of("View cart", "Checkout"));
        }
        return ChatReply.text("Just to confirm \u2014 reply \"yes\" to place the order or \"no\" to cancel.");
    }

    private ChatReply placeOrder(ChatSession session) {
        try {
            Customer customer = new Customer(
                    session.getDraftName(), session.getDraftPhone(), session.getDraftAddress());
            Order order = orders.place(session.getCart(), customer, session.getDiscountCode(), session.getId());

            session.setLastOrderId(order.getId());
            session.setDiscountCode(null);
            session.resetCheckout();

            String reply = "Order placed! \n\n"
                    + "Order ID: " + order.getId() + "\n"
                    + "Total: " + ChatText.money(order.total()) + "\n"
                    + "Status: " + order.getStatus().label() + " (simulated tracking)\n\n"
                    + "Ask me \"track " + order.getId() + "\" anytime to check on it.";

            return ChatReply.withOrder(reply,
                    List.of("Track order", "Order history", "Show menu"), order);
        } catch (AppException e) {
            return ChatReply.text("I couldn't place the order: " + e.getMessage(),
                    List.of("View cart", "Checkout"));
        }
    }

    private String confirmationSummary(ChatSession session) {
        double subtotal = session.getCart().subtotal();
        String code = session.getDiscountCode();
        double discount = 0;

        if (code != null) {
            try {
                discount = discounts.amountFor(code, subtotal);
            } catch (ValidationException e) {
                // Coupon no longer applies (e.g. the cart dropped below its minimum).
                session.setDiscountCode(null);
                code = null;
            }
        }
        double total = Math.max(0.0, subtotal - discount);

        StringBuilder text = new StringBuilder("Almost there! Here's your summary:\n\n");
        text.append(ChatText.cartSummary(session.getCart())).append('\n');
        if (code != null) {
            text.append("Coupon ").append(code).append(": -").append(ChatText.money(discount)).append('\n');
        }
        text.append("Total payable: ").append(ChatText.money(total)).append("\n\n")
                .append("Deliver to: ").append(session.getDraftName())
                .append(", ").append(session.getDraftPhone()).append('\n')
                .append(session.getDraftAddress()).append("\n\n")
                .append("Reply \"yes\" to confirm or \"no\" to cancel.");

        return text.toString();
    }
}
