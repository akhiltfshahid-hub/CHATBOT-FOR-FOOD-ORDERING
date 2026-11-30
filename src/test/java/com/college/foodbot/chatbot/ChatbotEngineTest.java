package com.college.foodbot.chatbot;

import com.college.foodbot.model.Cart;
import com.college.foodbot.service.CartService;
import com.college.foodbot.service.DiscountService;
import com.college.foodbot.service.MenuService;
import com.college.foodbot.service.OrderService;
import com.college.foodbot.repository.JsonMenuRepository;
import com.college.foodbot.repository.JsonOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatbotEngineTest {

    @TempDir
    Path tempDir;

    private ChatbotEngine engine;
    private CartService carts;

    @BeforeEach
    void setUp() {
        MenuService menu = new MenuService(new JsonMenuRepository(tempDir));
        carts = new CartService();
        DiscountService discounts = new DiscountService();
        OrderService orders = new OrderService(new JsonOrderRepository(tempDir), discounts);
        engine = new ChatbotEngine(menu, carts, orders, discounts);
    }

    private Cart cart(String session) {
        return carts.cartFor(session);
    }

    /** Reaches the ADDRESS stage; the caller supplies the address and "yes". */
    private void startCheckout(String session) {
        engine.respond(session, "checkout");
        engine.respond(session, "Asha");
        engine.respond(session, "9876543210");
    }

    @Test
    void greetsAndListsAll25Dishes() {
        assertTrue(engine.respond("s1", "hi").message().toLowerCase().contains("assistant"));

        ChatReply menu = engine.respond("s1", "show menu");
        assertNotNull(menu.items());
        assertEquals(25, menu.items().size());
        assertTrue(menu.items().stream().allMatch(item -> !item.getImageUrl().isBlank()));
    }

    @Test
    void addsDishesWithNumbersAndWords() {
        ChatReply reply = engine.respond("s1", "add 2 paneer tikka");
        assertTrue(reply.message().contains("Added 2 x Paneer Tikka"));
        assertEquals(2, cart("s1").itemCount());
        assertEquals(500.0, cart("s1").subtotal(), 1e-9);

        engine.respond("s1", "add two mango lassi");
        assertEquals(4, cart("s1").itemCount());
        assertTrue(cart("s1").find("mango-lassi").isPresent());
    }

    @Test
    void addsPluralDishNames() {
        ChatReply reply = engine.respond("s1", "add two chicken biryanis");
        assertTrue(reply.message().contains("Chicken Biryani"));
        assertEquals(2, cart("s1").itemCount());
        assertEquals(800.0, cart("s1").subtotal(), 1e-9);
    }

    @Test
    void greetingPlusCommandStillAdds() {
        ChatReply reply = engine.respond("s1", "hello, add 2 paneer tikka");
        assertTrue(reply.message().contains("Added"));
        assertEquals(2, cart("s1").itemCount());
    }

    @Test
    void unknownDishGetsHelpfulReply() {
        ChatReply reply = engine.respond("s1", "add sushi");
        assertTrue(reply.message().contains("couldn't find"));
        assertTrue(cart("s1").isEmpty());
    }

    @Test
    void searchesTheMenuByDishName() {
        ChatReply reply = engine.respond("s1", "show biryani");
        assertNotNull(reply.items());
        assertEquals(3, reply.items().size());
        assertTrue(reply.items().stream().allMatch(item -> item.getName().contains("Biryani")));
    }

    @Test
    void recommendsVegetarianDishes() {
        ChatReply reply = engine.respond("s1", "recommend vegetarian food");
        assertNotNull(reply.items());
        assertFalse(reply.items().isEmpty());
        assertTrue(reply.items().stream().allMatch(item -> item.isVegetarian()));
        assertTrue(reply.message().contains("vegetarian"));
    }

    @Test
    void viewsRemovesAndCalculatesCart() {
        engine.respond("s1", "add 3 fresh lime soda");

        ChatReply view = engine.respond("s1", "view cart");
        assertTrue(view.message().contains("Fresh Lime Soda"));
        assertTrue(view.message().contains("Subtotal"));

        ChatReply total = engine.respond("s1", "calculate total");
        assertTrue(total.message().contains("Total payable: ₹360.00"));

        engine.respond("s1", "remove 2 lime soda");
        assertEquals(1, cart("s1").itemCount());

        engine.respond("s1", "add pizza");
        assertTrue(cart("s1").find("margherita-pizza").isPresent());
        engine.respond("s1", "remove pizza");
        assertTrue(cart("s1").find("margherita-pizza").isEmpty(), "pizza should be removed");
        assertEquals(1, cart("s1").itemCount(), "the remaining lime soda should stay");
    }

    @Test
    void clearCartEmptiesEverything() {
        engine.respond("s1", "add 2 paneer tikka");
        engine.respond("s1", "clear cart");
        assertTrue(cart("s1").isEmpty());
    }

    @Test
    void couponIsAppliedAtCheckout() {
        engine.respond("s1", "add 2 paneer tikka"); // 500
        ChatReply coupon = engine.respond("s1", "apply coupon WELCOME10");
        assertTrue(coupon.message().contains("WELCOME10"));

        startCheckout("s1");
        ChatReply summary = engine.respond("s1", "12 MG Road, Pune");
        assertTrue(summary.message().contains("WELCOME10"));
        assertTrue(summary.message().contains("Total payable"));

        ChatReply placed = engine.respond("s1", "yes");
        assertNotNull(placed.order());
        assertEquals(450.0, placed.order().total(), 1e-9);
        assertTrue(cart("s1").isEmpty());
    }

    @Test
    void checkoutValidatesPhoneAndCanBeCancelled() {
        engine.respond("s1", "add fresh lime soda");
        engine.respond("s1", "checkout");
        engine.respond("s1", "Asha");

        ChatReply badPhone = engine.respond("s1", "123");
        assertTrue(badPhone.message().contains("10 digits"));

        ChatReply cancelled = engine.respond("s1", "cancel");
        assertTrue(cancelled.message().toLowerCase().contains("cancelled"));
        assertFalse(cart("s1").isEmpty(), "cart should survive a cancelled checkout");
    }

    @Test
    void tracksAnOrderAfterCheckout() {
        engine.respond("s1", "add fresh lime soda");
        startCheckout("s1");
        engine.respond("s1", "12 MG Road, Pune");
        ChatReply placed = engine.respond("s1", "yes");
        assertNotNull(placed.order());

        ChatReply tracked = engine.respond("s1", "track " + placed.order().getId());
        assertTrue(tracked.message().contains(placed.order().getId()));
        assertTrue(tracked.message().contains("Status:"));
        assertTrue(tracked.message().contains("step 1 of 5"));
        assertTrue(tracked.message().contains("not live GPS"));
        assertNotNull(tracked.order());
    }

    @Test
    void showsOrderHistoryAfterCheckout() {
        engine.respond("s1", "add paneer tikka");
        startCheckout("s1");
        engine.respond("s1", "12 MG Road, Pune");
        String orderId = engine.respond("s1", "yes").order().getId();

        ChatReply history = engine.respond("s1", "show order history");
        assertNotNull(history.orders());
        assertEquals(1, history.orders().size());
        assertEquals(orderId, history.orders().get(0).getId());
    }

    @Test
    void fallbackForUnrecognisedInput() {
        ChatReply reply = engine.respond("s1", "tell me a joke");
        assertTrue(reply.message().contains("not sure"));
    }
}
