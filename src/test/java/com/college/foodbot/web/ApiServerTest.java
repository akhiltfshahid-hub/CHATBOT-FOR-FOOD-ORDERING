package com.college.foodbot.web;

import com.college.foodbot.api.CartView;
import com.college.foodbot.api.ChatResponse;
import com.college.foodbot.chatbot.ChatbotEngine;
import com.college.foodbot.repository.JsonMenuRepository;
import com.college.foodbot.repository.JsonOrderRepository;
import com.college.foodbot.service.CartService;
import com.college.foodbot.service.DiscountService;
import com.college.foodbot.service.MenuService;
import com.college.foodbot.service.OrderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Boots the real server on an ephemeral port and drives it over HTTP, proving
 * routing, JSON binding, status codes and the full chat-to-order journey.
 */
class ApiServerTest {

    @TempDir
    Path tempDir;

    private ApiServer server;
    private String base;
    private HttpClient client;

    @BeforeEach
    void setUp() throws Exception {
        MenuService menu = new MenuService(new JsonMenuRepository(tempDir));
        CartService carts = new CartService();
        DiscountService discounts = new DiscountService();
        OrderService orders = new OrderService(new JsonOrderRepository(tempDir), discounts);
        ChatbotEngine engine = new ChatbotEngine(menu, carts, orders, discounts);

        server = new ApiServer(0, new ApiHandler(menu, carts, orders, engine), new StaticHandler());
        server.start();
        base = "http://localhost:" + server.port();
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    @Test
    void servesHealthAndAll25Dishes() throws Exception {
        HttpResponse<String> health = send("GET", "/api/health", null);
        assertEquals(200, health.statusCode());
        assertTrue(health.body().contains("\"menuItems\":25"));

        HttpResponse<String> menu = send("GET", "/api/menu", null);
        assertEquals(200, menu.statusCode());
        assertTrue(menu.body().contains("Paneer Tikka"));
        assertTrue(menu.body().contains("\"kind\":\"FOOD\""));
        assertTrue(menu.body().contains("\"kind\":\"BEVERAGE\""));
        assertTrue(menu.body().contains("/images/paneer-tikka.jpg"));
        assertTrue(menu.body().contains("\"rating\":4.7"));
        assertTrue(menu.body().contains("\"category\":\"Biryani\""));
    }

    @Test
    void menuFiltersWorkOverHttp() throws Exception {
        HttpResponse<String> biryani = send("GET", "/api/menu?q=biryani", null);
        assertEquals(200, biryani.statusCode());
        assertTrue(biryani.body().contains("Chicken Biryani"));
        assertTrue(biryani.body().contains("Veg Biryani"));
        assertFalse(biryani.body().contains("Margherita Pizza"));

        HttpResponse<String> veg = send("GET", "/api/menu?veg=true&sort=rating", null);
        assertEquals(200, veg.statusCode());
        assertFalse(veg.body().contains("Chicken Biryani"));
        assertTrue(veg.body().contains("Paneer Tikka"));

        HttpResponse<String> pizzas = send("GET", "/api/menu?category=Pizza", null);
        assertEquals(200, pizzas.statusCode());
        assertTrue(pizzas.body().contains("Farmhouse Pizza"));
        assertFalse(pizzas.body().contains("Samosa"));
    }

    @Test
    void chatAddsToCartAndReturnsState() throws Exception {
        HttpResponse<String> response = send("POST", "/api/chat", chat("t1", "add 2 paneer tikka"));
        assertEquals(200, response.statusCode());

        ChatResponse body = Json.fromBytes(response.body().getBytes(StandardCharsets.UTF_8), ChatResponse.class);
        assertEquals(2, body.cart().itemCount());
        assertEquals(500.0, body.cart().subtotal(), 1e-9);
        assertTrue(body.reply().contains("Added 2 x Paneer Tikka"));
    }

    @Test
    void fullChatCheckoutThenTrackAndAdvance() throws Exception {
        send("POST", "/api/chat", chat("t2", "add fresh lime soda"));
        send("POST", "/api/chat", chat("t2", "checkout"));
        send("POST", "/api/chat", chat("t2", "Asha"));
        send("POST", "/api/chat", chat("t2", "9876543210"));
        send("POST", "/api/chat", chat("t2", "12 MG Road, Pune"));

        HttpResponse<String> placed = send("POST", "/api/chat", chat("t2", "yes"));
        assertEquals(200, placed.statusCode());
        ChatResponse body = Json.fromBytes(placed.body().getBytes(StandardCharsets.UTF_8), ChatResponse.class);
        assertNotNull(body.order());
        String orderId = body.order().id();
        assertTrue(orderId.startsWith("ORD-"));
        assertEquals(1, body.order().step());

        HttpResponse<String> fetched = send("GET", "/api/orders/" + orderId, null);
        assertEquals(200, fetched.statusCode());
        assertTrue(fetched.body().contains("PLACED"));
        assertTrue(fetched.body().contains("\"simulated\":true"));

        HttpResponse<String> status = send("GET", "/api/orders/" + orderId + "/status", null);
        assertEquals(200, status.statusCode());
        assertTrue(status.body().contains("\"status\":\"PLACED\""));
        assertTrue(status.body().contains("Restaurant confirmed"));
        assertTrue(status.body().contains("not live GPS tracking"));

        HttpResponse<String> advanced = send("POST", "/api/orders/" + orderId + "/advance", "{}");
        assertEquals(200, advanced.statusCode());
        assertTrue(advanced.body().contains("RESTAURANT_CONFIRMED"));

        HttpResponse<String> history = send("GET", "/api/orders?sessionId=t2", null);
        assertEquals(200, history.statusCode());
        assertTrue(history.body().contains(orderId));
        assertFalse(history.body().contains("ORD-00000000-0000"));
    }

    @Test
    void restCheckoutAndExplicitStatusWork() throws Exception {
        HttpResponse<String> added = send("POST", "/api/cart",
                "{\"sessionId\":\"t3\",\"itemId\":\"paneer-tikka\",\"quantity\":2}");
        assertEquals(200, added.statusCode());

        HttpResponse<String> placed = send("POST", "/api/orders",
                "{\"sessionId\":\"t3\",\"name\":\"Asha\",\"phone\":\"9876543210\","
                        + "\"address\":\"12 MG Road, Pune\",\"discountCode\":\"WELCOME10\"}");
        assertEquals(201, placed.statusCode());
        assertFalse(placed.body().contains("WELCOME10"), "the DTO exposes the amount, not the coupon code");
        assertTrue(placed.body().contains("450.0"));

        String id = Json.fromBytes(placed.body().getBytes(StandardCharsets.UTF_8),
                com.college.foodbot.api.OrderView.class).id();
        HttpResponse<String> jumped = send("POST", "/api/orders/" + id + "/status",
                "{\"status\":\"OUT_FOR_DELIVERY\"}");
        assertEquals(200, jumped.statusCode());
        assertTrue(jumped.body().contains("OUT_FOR_DELIVERY"));
        assertEquals(4, Json.fromBytes(jumped.body().getBytes(StandardCharsets.UTF_8),
                com.college.foodbot.api.OrderStatusView.class).step());

        HttpResponse<String> backwards = send("POST", "/api/orders/" + id + "/status",
                "{\"status\":\"PREPARING\"}");
        assertEquals(409, backwards.statusCode());
    }

    @Test
    void restCartEndpointsWork() throws Exception {
        HttpResponse<String> added = send("POST", "/api/cart",
                "{\"sessionId\":\"t4\",\"itemId\":\"fresh-lime-soda\",\"quantity\":3}");
        assertEquals(200, added.statusCode());
        CartView afterAdd = Json.fromBytes(added.body().getBytes(StandardCharsets.UTF_8), CartView.class);
        assertEquals(3, afterAdd.itemCount());
        assertEquals(360.0, afterAdd.subtotal(), 1e-9);

        HttpResponse<String> patched = send("PATCH", "/api/cart",
                "{\"sessionId\":\"t4\",\"itemId\":\"fresh-lime-soda\",\"quantity\":1}");
        CartView afterPatch = Json.fromBytes(patched.body().getBytes(StandardCharsets.UTF_8), CartView.class);
        assertEquals(1, afterPatch.itemCount());

        HttpResponse<String> deleted = send("DELETE",
                "/api/cart?sessionId=t4&itemId=fresh-lime-soda", null);
        CartView afterDelete = Json.fromBytes(deleted.body().getBytes(StandardCharsets.UTF_8), CartView.class);
        assertEquals(0, afterDelete.itemCount());
    }

    @Test
    void servesTheFrontendAndDishImages() throws Exception {
        HttpResponse<String> index = send("GET", "/", null);
        assertEquals(200, index.statusCode());
        assertTrue(index.body().contains("Spice Route"));
        assertEquals("text/html; charset=utf-8",
                index.headers().firstValue("Content-Type").orElse(""));

        HttpResponse<String> script = send("GET", "/js/app.js", null);
        assertEquals(200, script.statusCode());
        assertTrue(script.body().contains("sendMessage"));

        HttpResponse<String> styles = send("GET", "/css/styles.css", null);
        assertEquals(200, styles.statusCode());
        assertTrue(styles.body().contains(".chat-panel"));

        HttpResponse<String> image = send("GET", "/images/paneer-tikka.jpg", null);
        assertEquals(200, image.statusCode());
        assertEquals("image/jpeg", image.headers().firstValue("Content-Type").orElse(""));

        assertEquals(404, send("GET", "/missing.png", null).statusCode());
    }

    @Test
    void reportsErrorsWithProperStatusCodes() throws Exception {
        assertEquals(400, send("POST", "/api/chat",
                "{\"sessionId\":\"t5\",\"message\":\"\"}").statusCode());
        assertEquals(400, send("GET", "/api/orders/ORD-BAD", null).statusCode());
        assertEquals(404, send("GET", "/api/orders/ORD-00000000-0000", null).statusCode());
        assertEquals(405, send("GET", "/api/chat", null).statusCode());
        assertEquals(404, send("POST", "/api/cart",
                "{\"sessionId\":\"t6\",\"itemId\":\"NOPE\",\"quantity\":1}").statusCode());
        assertEquals(400, send("POST", "/api/orders/ORD-00000000-0000/status",
                "{\"status\":\"NOPE\"}").statusCode());
    }

    private String chat(String sessionId, String message) {
        return "{\"sessionId\":\"" + sessionId + "\",\"message\":\"" + message.replace("\"", "\\\"") + "\"}";
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/json");
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.method(method, HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8));
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
