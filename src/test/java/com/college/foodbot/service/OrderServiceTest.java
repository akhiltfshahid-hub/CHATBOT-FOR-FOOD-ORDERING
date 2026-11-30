package com.college.foodbot.service;

import com.college.foodbot.error.ConflictException;
import com.college.foodbot.error.ValidationException;
import com.college.foodbot.model.Cart;
import com.college.foodbot.model.Customer;
import com.college.foodbot.model.MenuItem;
import com.college.foodbot.model.Order;
import com.college.foodbot.model.OrderStatus;
import com.college.foodbot.repository.JsonMenuRepository;
import com.college.foodbot.repository.JsonOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceTest {

    @TempDir
    Path tempDir;

    private MenuService menu;
    private CartService carts;
    private OrderService orders;

    private static final Customer CUSTOMER =
            new Customer("Asha", "9876543210", "12 MG Road, Pune");

    @BeforeEach
    void setUp() {
        menu = new MenuService(new JsonMenuRepository(tempDir));
        carts = new CartService();
        orders = new OrderService(new JsonOrderRepository(tempDir), new DiscountService());
    }

    @Test
    void checkoutAppliesCouponAndEmptiesCart() {
        Cart cart = carts.cartFor("session-1");
        cart.add(menu.require("paneer-tikka"), 2); // (240 + 10 packaging) x 2 = 500

        Order order = orders.place(cart, CUSTOMER, "WELCOME10", "session-1");

        assertEquals(500.0, order.subtotal(), 1e-9);
        assertEquals(50.0, order.getDiscountAmount(), 1e-9);
        assertEquals(450.0, order.total(), 1e-9);
        assertEquals("session-1", order.getSessionId());
        assertTrue(cart.isEmpty(), "cart must be cleared after checkout");
        assertEquals(OrderStatus.PLACED, orders.require(order.getId()).getStatus());
    }

    @Test
    void rejectsEmptyCart() {
        Cart cart = carts.cartFor("session-2");
        assertThrows(ValidationException.class, () -> orders.place(cart, CUSTOMER, null));
    }

    @Test
    void rejectsUnknownCouponAndSmallOrders() {
        Cart cart = carts.cartFor("session-3");
        cart.add(menu.require("fresh-lime-soda"), 1); // 120 rupees

        assertThrows(ValidationException.class, () -> orders.place(cart, CUSTOMER, "NOPE99"));
        assertThrows(ValidationException.class, () -> orders.place(cart, CUSTOMER, "STUDENT15"));
        // Cart is untouched by a failed checkout.
        assertEquals(1, cart.itemCount());
    }

    @Test
    void statusAdvancesThroughFiveStagesThenRefusesIllegalTransitions() {
        Cart cart = carts.cartFor("session-4");
        cart.add(menu.require("fresh-lime-soda"), 1);
        Order order = orders.place(cart, CUSTOMER, null, "session-4");

        assertEquals(OrderStatus.RESTAURANT_CONFIRMED, orders.advance(order.getId()).getStatus());
        assertEquals(OrderStatus.PREPARING, orders.advance(order.getId()).getStatus());
        assertEquals(OrderStatus.OUT_FOR_DELIVERY, orders.advance(order.getId()).getStatus());
        assertEquals(OrderStatus.DELIVERED, orders.advance(order.getId()).getStatus());

        assertEquals(OrderStatus.DELIVERED, orders.require(order.getId()).getStatus());
        assertThrows(ConflictException.class, () -> orders.advance(order.getId()));
        assertThrows(ConflictException.class, () -> orders.cancel(order.getId()));
    }

    @Test
    void statusCanBeJumpedForwardForTheDemoAndRejectsBackwardsMoves() {
        Cart cart = carts.cartFor("session-demo");
        cart.add(menu.require("samosa"), 1);
        Order order = orders.place(cart, CUSTOMER, null, "session-demo");

        assertEquals(OrderStatus.OUT_FOR_DELIVERY,
                orders.setStatus(order.getId(), OrderStatus.OUT_FOR_DELIVERY).getStatus());
        assertThrows(ConflictException.class,
                () -> orders.setStatus(order.getId(), OrderStatus.PREPARING));
    }

    @Test
    void fuzzyMenuMatchingFindsTheRightDish() {
        MenuItem tikka = menu.findBestMatch("please add 2 paneer tikka").orElseThrow();
        assertEquals("paneer-tikka", tikka.getId());

        MenuItem lime = menu.findBestMatch("i want a fresh lime soda").orElseThrow();
        assertEquals("fresh-lime-soda", lime.getId());

        assertTrue(menu.findBestMatch("do you sell sushi").isEmpty());
    }

    @Test
    void orderIdsAreUniqueAndValidated() {
        Cart cart = carts.cartFor("session-5");
        cart.add(menu.require("fresh-lime-soda"), 1);
        String first = orders.place(cart, CUSTOMER, null, "session-5").getId();

        cart.add(menu.require("fresh-lime-soda"), 1);
        String second = orders.place(cart, CUSTOMER, null, "session-5").getId();

        assertFalse(first.equals(second), "order ids must differ");
        assertTrue(OrderService.isValidOrderId(first));
        assertThrows(ValidationException.class, () -> orders.require("ORD-BAD"));
    }

    @Test
    void historyIsScopedToTheSession() {
        Cart cart = carts.cartFor("session-a");
        cart.add(menu.require("samosa"), 1);
        Order first = orders.place(cart, CUSTOMER, null, "session-a");

        Cart otherCart = carts.cartFor("session-b");
        otherCart.add(menu.require("samosa"), 1);
        orders.place(otherCart, CUSTOMER, null, "session-b");

        assertEquals(1, orders.historyForSession("session-a").size());
        assertEquals(first.getId(), orders.historyForSession("session-a").get(0).getId());
        assertEquals(1, orders.historyForSession("session-b").size());
        assertThrows(ValidationException.class, () -> orders.historyForSession(""));
    }
}
