package com.college.foodbot.chatbot;

/**
 * What the customer is trying to do.
 *
 * <p><b>OOP concept: type-safe enumeration.</b> Each handler declares the one
 * intent it owns, so routing is a map lookup rather than a long if/else chain.</p>
 */
public enum Intent {
    GREETING,
    MENU,
    MENU_SEARCH,
    RECOMMEND_VEG,
    ADD_ITEM,
    REMOVE_ITEM,
    CLEAR_CART,
    VIEW_CART,
    CHECKOUT,
    TRACK_ORDER,
    ORDER_HISTORY,
    APPLY_COUPON,
    HELP,
    THANKS,
    FALLBACK
}
