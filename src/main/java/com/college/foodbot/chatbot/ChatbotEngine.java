package com.college.foodbot.chatbot;

import com.college.foodbot.error.ValidationException;
import com.college.foodbot.service.CartService;
import com.college.foodbot.service.DiscountService;
import com.college.foodbot.service.MenuService;
import com.college.foodbot.service.OrderService;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Entry point for every chat message.
 *
 * <p><b>OOP concept: polymorphism through a handler registry.</b> The engine
 * holds a map of {@link IntentHandler} implementations and dispatches by intent.
 * It contains no business rules of its own.</p>
 */
public class ChatbotEngine {

    private final Map<Intent, IntentHandler> handlers;
    private final IntentMatcher matcher = new IntentMatcher();
    private final CheckoutFlow checkoutFlow;
    private final CartService carts;
    private final Map<String, ChatSession> sessions = new ConcurrentHashMap<>();

    public ChatbotEngine(MenuService menu, CartService carts,
                         OrderService orders, DiscountService discounts) {
        this.carts = carts;
        this.checkoutFlow = new CheckoutFlow(orders, discounts);

        List<IntentHandler> registered = List.of(
                new GreetingHandler(),
                new MenuHandler(menu),
                new MenuSearchHandler(menu),
                new RecommendVegHandler(menu),
                new AddItemHandler(menu),
                new RemoveItemHandler(menu),
                new ClearCartHandler(),
                new ViewCartHandler(discounts),
                new TrackOrderHandler(orders),
                new OrderHistoryHandler(orders),
                new ApplyCouponHandler(discounts),
                new HelpHandler(),
                new ThanksHandler(),
                new FallbackHandler());

        Map<Intent, IntentHandler> byIntent = new EnumMap<>(Intent.class);
        for (IntentHandler handler : registered) {
            byIntent.put(handler.intent(), handler);
        }
        this.handlers = Collections.unmodifiableMap(byIntent);
    }

    /** Exposes a session for read-only API needs such as the active coupon. */
    public java.util.Optional<ChatSession> session(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return java.util.Optional.empty();
        }
        return java.util.Optional.ofNullable(sessions.get(sessionId.strip()));
    }

    public ChatReply respond(String sessionId, String message) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ValidationException("A sessionId is required");
        }
        if (message == null || message.isBlank()) {
            throw new ValidationException("Message must not be empty");
        }

        String id = sessionId.strip();
        ChatSession session = sessions.computeIfAbsent(id,
                key -> new ChatSession(key, carts.cartFor(key)));

        // Mid-checkout replies are answers, not new commands.
        if (checkoutFlow.isActive(session)) {
            return checkoutFlow.handle(session, message);
        }

        Intent intent = matcher.match(message);
        if (intent == Intent.CHECKOUT) {
            return checkoutFlow.start(session);
        }

        IntentHandler handler = handlers.getOrDefault(intent, handlers.get(Intent.FALLBACK));
        return handler.handle(session, message);
    }
}
