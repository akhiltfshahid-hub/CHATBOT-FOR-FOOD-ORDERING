package com.college.foodbot.repository;

import com.college.foodbot.model.Cart;
import com.college.foodbot.model.Customer;
import com.college.foodbot.model.FoodItem;
import com.college.foodbot.model.MenuItem;
import com.college.foodbot.model.Order;
import com.college.foodbot.model.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonPersistenceTest {

    @TempDir
    Path tempDir;

    @Test
    void seedsMenuFileAndReloadsAll25Dishes() {
        JsonMenuRepository repository = new JsonMenuRepository(tempDir);

        assertEquals(25, repository.findAll().size());
        assertTrue(Files.exists(tempDir.resolve("menu.json")), "menu.json should be created");

        // A second instance reads the same file back.
        JsonMenuRepository reloaded = new JsonMenuRepository(tempDir);
        assertEquals(25, reloaded.findAll().size());

        MenuItem tikka = reloaded.findById("paneer-tikka").orElseThrow();
        assertInstanceOf(FoodItem.class, tikka, "kind discriminator must restore the subclass");
        assertEquals(250.0, tikka.price(), 1e-9);
        assertEquals("North Indian", tikka.getCategory());
        assertEquals("/images/paneer-tikka.jpg", tikka.getImageUrl());
        assertEquals(4.7, tikka.getRating(), 1e-9);
        assertEquals(20, tikka.getPrepMinutes());
        assertTrue(tikka.isVegetarian());

        MenuItem lime = reloaded.findById("fresh-lime-soda").orElseThrow();
        assertEquals(120.0, lime.price(), 1e-9);
        assertEquals("Beverages", lime.getCategory());
    }

    @Test
    void persistsOrdersAcrossReload() {
        JsonOrderRepository repository = new JsonOrderRepository(tempDir);
        Customer customer = new Customer("Asha", "9876543210", "12 MG Road, Pune");

        Cart cart = new Cart();
        cart.add(new FoodItem("paneer-tikka", "Paneer Tikka", "grilled", 200,
                true, true, 2, "North Indian", "/images/paneer-tikka.jpg", 4.7, 20), 2);

        Order order = Order.place("ORD-20261127-0001", customer, cart.snapshot(), 20.0, "s-ash");
        repository.save(order);

        JsonOrderRepository reloaded = new JsonOrderRepository(tempDir);
        Order loaded = reloaded.findById("ORD-20261127-0001").orElseThrow();

        assertEquals(2, loaded.itemCount());
        assertEquals(420.0, loaded.subtotal(), 1e-9);
        assertEquals(400.0, loaded.total(), 1e-9);
        assertEquals(OrderStatus.PLACED, loaded.getStatus());
        assertEquals("Asha", loaded.getCustomer().getName());
        assertEquals("s-ash", loaded.getSessionId());
        assertEquals(1, reloaded.findByCustomerPhone("98765 43210").size());
        assertEquals(1, reloaded.findBySessionId("s-ash").size());
    }

    @Test
    void statusChangesSurviveRestart() {
        JsonOrderRepository repository = new JsonOrderRepository(tempDir);
        Customer customer = new Customer("Asha", "9876543210", "12 MG Road, Pune");
        Cart cart = new Cart();
        cart.add(new FoodItem("samosa", "Samosa", " snack ", 40, true, true, 2,
                "Street Food", "/images/samosa.jpg", 4.4, 10), 1);

        Order order = Order.place("ORD-20261127-0002", customer, cart.snapshot(), 0.0);
        order.setStatus(OrderStatus.RESTAURANT_CONFIRMED);
        repository.save(order);

        JsonOrderRepository reloaded = new JsonOrderRepository(tempDir);
        assertEquals(OrderStatus.RESTAURANT_CONFIRMED,
                reloaded.findById("ORD-20261127-0002").orElseThrow().getStatus());
    }

    @Test
    void availabilityChangeSurvivesRestart() {
        JsonMenuRepository repository = new JsonMenuRepository(tempDir);
        repository.updateAvailability("samosa", false);

        JsonMenuRepository reloaded = new JsonMenuRepository(tempDir);
        assertFalse(reloaded.findById("samosa").orElseThrow().isAvailable());
    }
}
