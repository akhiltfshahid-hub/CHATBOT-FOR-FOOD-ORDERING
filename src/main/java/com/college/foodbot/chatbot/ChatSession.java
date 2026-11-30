package com.college.foodbot.chatbot;

import com.college.foodbot.model.Cart;

/**
 * Per-conversation state: the basket, any coupon, and the checkout draft.
 *
 * <p><b>OOP concept: encapsulation.</b> Every field is private; the checkout
 * flow moves the stage through methods instead of exposing raw assignment.</p>
 */
public class ChatSession {

    private final String id;
    private final Cart cart;

    private CheckoutStage stage = CheckoutStage.NONE;
    private String draftName;
    private String draftPhone;
    private String draftAddress;
    private String discountCode;
    private String lastOrderId;

    public ChatSession(String id, Cart cart) {
        this.id = id;
        this.cart = cart;
    }

    public String getId() {
        return id;
    }

    public Cart getCart() {
        return cart;
    }

    public CheckoutStage getStage() {
        return stage;
    }

    public void setStage(CheckoutStage stage) {
        this.stage = stage;
    }

    public String getDraftName() {
        return draftName;
    }

    public void setDraftName(String draftName) {
        this.draftName = draftName;
    }

    public String getDraftPhone() {
        return draftPhone;
    }

    public void setDraftPhone(String draftPhone) {
        this.draftPhone = draftPhone;
    }

    public String getDraftAddress() {
        return draftAddress;
    }

    public void setDraftAddress(String draftAddress) {
        this.draftAddress = draftAddress;
    }

    public String getDiscountCode() {
        return discountCode;
    }

    public void setDiscountCode(String discountCode) {
        this.discountCode = discountCode;
    }

    public String getLastOrderId() {
        return lastOrderId;
    }

    public void setLastOrderId(String lastOrderId) {
        this.lastOrderId = lastOrderId;
    }

    /** Clears the checkout draft but keeps the cart and coupon. */
    public void resetCheckout() {
        this.stage = CheckoutStage.NONE;
        this.draftName = null;
        this.draftPhone = null;
        this.draftAddress = null;
    }
}
