package com.college.foodbot.chatbot;

/** Stages of the multi-turn checkout conversation. */
public enum CheckoutStage {
    NONE,
    NAME,
    PHONE,
    ADDRESS,
    CONFIRM
}
