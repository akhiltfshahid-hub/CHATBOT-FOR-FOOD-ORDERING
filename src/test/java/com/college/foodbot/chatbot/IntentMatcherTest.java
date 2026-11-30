package com.college.foodbot.chatbot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IntentMatcherTest {

    private final IntentMatcher matcher = new IntentMatcher();

    @Test
    void overlappingPhrasesResolveToTheRightIntent() {
        assertEquals(Intent.ADD_ITEM, matcher.match("add to cart"));
        assertEquals(Intent.VIEW_CART, matcher.match("view cart"));
        assertEquals(Intent.REMOVE_ITEM, matcher.match("remove chai"));
        assertEquals(Intent.CLEAR_CART, matcher.match("clear cart"));
        assertEquals(Intent.CHECKOUT, matcher.match("checkout"));
        assertEquals(Intent.CHECKOUT, matcher.match("place my order"));
        assertEquals(Intent.TRACK_ORDER, matcher.match("track ORD-20261126-0001"));
        assertEquals(Intent.APPLY_COUPON, matcher.match("apply coupon WELCOME10"));
        assertEquals(Intent.MENU, matcher.match("what do you have"));
        assertEquals(Intent.MENU_SEARCH, matcher.match("show biryani"));
        assertEquals(Intent.MENU_SEARCH, matcher.match("find pizza"));
        assertEquals(Intent.RECOMMEND_VEG, matcher.match("recommend vegetarian food"));
        assertEquals(Intent.VIEW_CART, matcher.match("calculate total"));
        assertEquals(Intent.ORDER_HISTORY, matcher.match("show order history"));
        assertEquals(Intent.HELP, matcher.match("help"));
        assertEquals(Intent.GREETING, matcher.match("hello"));
        assertEquals(Intent.THANKS, matcher.match("thanks"));
        assertEquals(Intent.FALLBACK, matcher.match("tell me a joke"));
    }

    @Test
    void greetingDoesNotSwallowCommands() {
        assertEquals(Intent.ADD_ITEM, matcher.match("hello, add a chai"));
        assertEquals(Intent.MENU, matcher.match("hey show me the menu"));
    }
}
