package com.college.foodbot.chatbot;

/**
 * Contract for one conversational capability.
 *
 * <p><b>OOP concept: interface + polymorphism.</b> The engine holds a map of
 * these and calls {@code handle} without knowing which concrete class runs, so
 * adding a new capability means adding one class, not editing the engine.</p>
 */
public interface IntentHandler {

    /** The single intent this handler is responsible for. */
    Intent intent();

    ChatReply handle(ChatSession session, String message);
}
