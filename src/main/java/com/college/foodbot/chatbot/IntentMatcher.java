package com.college.foodbot.chatbot;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Rule-based intent classifier.
 *
 * <p>Rules are evaluated in priority order, which matters for overlapping
 * phrases: "add to cart" must reach {@link Intent#ADD_ITEM} before the generic
 * {@link Intent#VIEW_CART} rule sees the word "cart".</p>
 */
public class IntentMatcher {

    private record Rule(Intent intent, Pattern pattern) {
    }

    private static final List<Rule> RULES = List.of(
            new Rule(Intent.HELP, Pattern.compile(
                    "\\b(help|what can you do|how (do|does) (this|it) work|guide me)\\b")),
            new Rule(Intent.CHECKOUT, Pattern.compile(
                    "\\b(checkout|check out|place (my |the )?order|confirm (my |the )?order|finish (my |the )?order|pay now)\\b")),
            new Rule(Intent.ORDER_HISTORY, Pattern.compile(
                    "\\b(order history|my orders|past orders|previous orders|all orders|order list)\\b")),
            new Rule(Intent.TRACK_ORDER, Pattern.compile(
                    "\\b(track|order status|status of|where is my order|where's my order)\\b|ord-\\d{8}-\\d{4}")),
            new Rule(Intent.CLEAR_CART, Pattern.compile(
                    "\\b(clear|empty) (my |the )?cart\\b")),
            new Rule(Intent.REMOVE_ITEM, Pattern.compile(
                    "\\b(remove|delete|take out|drop)\\b")),
            new Rule(Intent.ADD_ITEM, Pattern.compile(
                    "\\b(add|i want|i'd like|i would like|get me|order me|give me|i'll have|can i get|bring me)\\b")),
            new Rule(Intent.RECOMMEND_VEG, Pattern.compile(
                    "\\b(recommend|suggest).*\\b(veg|vegetarian)\\b|\\b(vegetarian|veg) (food|dishes|options|items|recommendation)\\b|\\bveg only\\b")),
            new Rule(Intent.VIEW_CART, Pattern.compile(
                    "\\b(cart|basket|total|bill|how much)\\b")),
            new Rule(Intent.MENU, Pattern.compile(
                    "\\b(menu|what do you have|show me|dishes|options|what can i eat|food list|i'm hungry)\\b")),
            // "show biryani" / "find pizza" etc. - after the specific menu/cart rules.
            new Rule(Intent.MENU_SEARCH, Pattern.compile(
                    "^(show|find|search|see|display|look for|browse)\\s+(?!menu\\b|cart\\b|order\\b|basket\\b|help\\b)(.+)$")),
            new Rule(Intent.APPLY_COUPON, Pattern.compile(
                    "\\b(coupon|promo|discount code|apply code|promo code)\\b")),
            new Rule(Intent.THANKS, Pattern.compile("\\b(thanks|thank you|thx)\\b")),
            // Greeting is checked last so "hello, add a chai" still adds the chai.
            new Rule(Intent.GREETING, Pattern.compile(
                    "^(hi|hello|hey|namaste|hola|yo|good (morning|afternoon|evening))\\b")));

    /** @return the best matching intent, or {@link Intent#FALLBACK}. */
    public Intent match(String message) {
        if (message == null || message.isBlank()) {
            return Intent.FALLBACK;
        }
        String text = message.toLowerCase(Locale.ROOT).strip();

        for (Rule rule : RULES) {
            if (rule.pattern().matcher(text).find()) {
                return rule.intent();
            }
        }
        return Intent.FALLBACK;
    }
}
