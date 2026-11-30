package com.college.foodbot.model;

import com.college.foodbot.interfaces.Priced;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the domain model: pricing polymorphism, cart rules and order state.
 */
class MenuPricingTest {

    private static FoodItem paneer() {
        // base 200 + 10 packaging = 210
        return new FoodItem("F1", "Paneer Tikka", "Char-grilled cottage cheese",
                200.0, true, true, 2, 15);
    }

    private static Beverage chai() {
        // hot, no surcharge = 30
        return new Beverage("B1", "Masala Chai", "Cardamom tea", 30.0, true, 150, true);
    }

    private static Beverage cola() {
        // iced: 60 + 15 = 75
        return new Beverage("B2", "Cola", "Chilled cola", 60.0, true, 300, false);
    }

    @Test
    void foodItemAddsPackagingCharge() {
        assertEquals(210.0, paneer().price(), 1e-9);
    }

    @Test
    void beveragePricingDependsOnHotOrIced() {
        assertEquals(30.0, chai().price(), 1e-9);
        assertEquals(75.0, cola().price(), 1e-9);
    }

    @Test
    void comboMealAppliesBundleDiscount() {
        ComboMeal combo = new ComboMeal("C1", "Chai + Tikka", "Combo deal",
                0.0, true, List.of(paneer(), chai()), 10.0);

        // (210 + 30) * 0.90 = 216
        assertEquals(216.0, combo.price(), 1e-9);
        assertEquals(10.0, combo.discountPercent(), 1e-9);
    }

    @Test
    void mixedCollectionPricesPolymorphically() {
        List<Priced> basket = List.of(paneer(), chai(), cola());

        double total = basket.stream().mapToDouble(Priced::price).sum();

        // 210 + 30 + 75
        assertEquals(315.0, total, 1e-9);
    }

    @Test
    void cartMergesDuplicateItemsAndRejectsUnavailable() {
        Cart cart = new Cart();
        cart.add(paneer(), 2);
        cart.add(paneer(), 1);
        cart.add(chai(), 2);

        assertEquals(2, cart.lines().size(), "two distinct products");
        assertEquals(3, cart.find("F1").orElseThrow().getQuantity(), "duplicate item should merge");
        assertEquals(5, cart.itemCount());
        assertEquals(690.0, cart.subtotal(), 1e-9); // 3*210 + 2*30

        cart.setQuantity("F1", 0);
        assertEquals(60.0, cart.subtotal(), 1e-9);

        FoodItem soldOut = new FoodItem("F9", "Sold Out", "n/a", 100, false, true, 0, 10);
        assertThrows(IllegalStateException.class, () -> cart.add(soldOut, 1));
        assertFalse(cart.isEmpty());
    }

    @Test
    void orderFreezesPricesAndTransitionsStatus() {
        Customer customer = new Customer("Asha", "98765 43210", "12 MG Road, Pune");
        Cart cart = new Cart();
        cart.add(paneer(), 2);
        cart.add(chai(), 1);

        Order order = Order.place("ORD-1001", customer, cart.snapshot(), 40.0);

        assertEquals(450.0, order.subtotal(), 1e-9); // 2*210 + 30
        assertEquals(410.0, order.total(), 1e-9);    // minus 40 discount
        assertEquals(3, order.itemCount());
        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertEquals(5, OrderStatus.trackingSteps().size());

        assertEquals(OrderStatus.RESTAURANT_CONFIRMED, order.advance());
        assertEquals(2, order.getStatus().step());
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertThrows(IllegalStateException.class, order::advance);
        assertTrue(order.getStatus().isTerminal());
    }

    @Test
    void menuItemsCarryPresentationMetadata() {
        FoodItem biryani = new FoodItem("chicken-biryani", "Chicken Biryani", "Spiced rice",
                390, true, false, 3, "Biryani", "/images/chicken-biryani.jpg", 4.8, 30);

        assertEquals("Biryani", biryani.getCategory());
        assertEquals("/images/chicken-biryani.jpg", biryani.getImageUrl());
        assertEquals(4.8, biryani.getRating(), 1e-9);
        assertEquals(30, biryani.getPrepMinutes());
        assertFalse(biryani.isVegetarian());

        assertThrows(IllegalArgumentException.class, () ->
                new FoodItem("bad", "Bad", "x", 10, true, true, 0,
                        "Mains", "/images/bad.jpg", 6.0, 10));
    }

    @Test
    void validationGuardsAgainstBadData() {
        assertThrows(IllegalArgumentException.class, () -> new Customer("  ", "9876543210", "Pune"));
        assertThrows(IllegalArgumentException.class, () -> new Customer("Asha", "123", "Pune"));
        assertThrows(IllegalArgumentException.class,
                () -> new FoodItem("F1", "Bad", "x", -5, true, true, 0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> new ComboMeal("C1", "Empty", "x", 0, true, List.of(), 10));
    }
}
