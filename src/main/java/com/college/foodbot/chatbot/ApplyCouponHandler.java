package com.college.foodbot.chatbot;

import com.college.foodbot.service.DiscountService;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Applies a coupon code to the session, ready for checkout. */
public class ApplyCouponHandler extends BaseHandler {

    private static final Pattern UPPERCASE_CODE = Pattern.compile("\\b[A-Z][A-Z0-9]{3,11}\\b");
    private static final Pattern ANY_WITH_DIGIT = Pattern.compile("\\b[A-Za-z0-9]*\\d[A-Za-z0-9]*\\b");

    private final DiscountService discounts;

    public ApplyCouponHandler(DiscountService discounts) {
        this.discounts = discounts;
    }

    @Override
    public Intent intent() {
        return Intent.APPLY_COUPON;
    }

    @Override
    public ChatReply handle(ChatSession session, String message) {
        String code = extractCode(message);
        if (code == null) {
            return ChatReply.text(
                    "Which code would you like to use? Available coupons: WELCOME10, STUDENT15, FEAST20.",
                    List.of("View cart", "Checkout"));
        }

        Optional<DiscountService.Discount> discount = discounts.lookup(code);
        if (discount.isEmpty()) {
            return ChatReply.text(
                    "'" + code + "' isn't a valid coupon. Try WELCOME10, STUDENT15 or FEAST20.",
                    List.of("View cart", "Checkout"));
        }

        session.setDiscountCode(code);
        return ChatReply.text(
                "Coupon " + code + " applied \u2014 " + discount.get().description()
                        + ". It will be applied when you check out.",
                List.of("View cart", "Checkout"));
    }

    private static String extractCode(String message) {
        Matcher upper = UPPERCASE_CODE.matcher(message);
        if (upper.find()) {
            return upper.group();
        }
        Matcher withDigit = ANY_WITH_DIGIT.matcher(message);
        if (withDigit.find()) {
            return withDigit.group().toUpperCase(Locale.ROOT);
        }
        return null;
    }
}
