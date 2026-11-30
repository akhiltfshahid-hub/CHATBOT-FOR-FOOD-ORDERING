package com.college.foodbot;

import com.college.foodbot.chatbot.ChatbotEngine;
import com.college.foodbot.repository.JsonMenuRepository;
import com.college.foodbot.repository.JsonOrderRepository;
import com.college.foodbot.repository.MenuRepository;
import com.college.foodbot.repository.OrderRepository;
import com.college.foodbot.service.CartService;
import com.college.foodbot.service.DiscountService;
import com.college.foodbot.service.MenuService;
import com.college.foodbot.service.OrderService;
import com.college.foodbot.web.ApiHandler;
import com.college.foodbot.web.ApiServer;
import com.college.foodbot.web.StaticHandler;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Application entry point: wires repositories, services, the chatbot engine and
 * the HTTP server, then blocks until the process is stopped.
 */
public final class Main {

    private static final int DEFAULT_PORT = 8080;

    private Main() {
    }

    public static void main(String[] args) {
        int port = resolvePort(args);
        Path dataDir = Path.of(System.getProperty("foodbot.data.dir", "data")).toAbsolutePath();

        MenuRepository menuRepository = new JsonMenuRepository(dataDir);
        OrderRepository orderRepository = new JsonOrderRepository(dataDir);

        MenuService menuService = new MenuService(menuRepository);
        CartService cartService = new CartService();
        DiscountService discountService = new DiscountService();
        OrderService orderService = new OrderService(orderRepository, discountService);
        ChatbotEngine engine = new ChatbotEngine(menuService, cartService, orderService, discountService);

        ApiServer server;
        try {
            server = new ApiServer(port,
                    new ApiHandler(menuService, cartService, orderService, engine),
                    new StaticHandler());
        } catch (IOException e) {
            System.err.println("Could not start the server on port " + port + ": " + e.getMessage());
            System.err.println("Is another process already using that port? Try: java -jar target\\food-ordering-chatbot.jar 8081");
            return;
        }

        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        server.start();
        System.out.println("==============================================");
        System.out.println("  FOOD ORDERING CHATBOT is running");
        System.out.println("  Web app : http://localhost:" + server.port());
        System.out.println("  API     : http://localhost:" + server.port() + "/api/health");
        System.out.println("  Data    : " + dataDir);
        System.out.println("  Press Ctrl+C to stop.");
        System.out.println("==============================================");
    }

    private static int resolvePort(String[] args) {
        String value = args.length > 0 ? args[0] : System.getenv("FOODBOT_PORT");
        if (value == null || value.isBlank()) {
            return DEFAULT_PORT;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < 0 || parsed > 65535) {
                throw new NumberFormatException("out of range");
            }
            return parsed;
        } catch (NumberFormatException e) {
            System.err.println("Invalid port '" + value + "', falling back to " + DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }
}
