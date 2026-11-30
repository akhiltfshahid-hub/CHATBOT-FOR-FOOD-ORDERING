package com.college.foodbot.web;

import com.college.foodbot.api.CartMutation;
import com.college.foodbot.api.CartView;
import com.college.foodbot.api.ChatRequest;
import com.college.foodbot.api.ChatResponse;
import com.college.foodbot.api.CheckoutRequest;
import com.college.foodbot.api.MenuItemView;
import com.college.foodbot.api.OrderStatusView;
import com.college.foodbot.api.OrderView;
import com.college.foodbot.api.StatusUpdateRequest;
import com.college.foodbot.chatbot.ChatReply;
import com.college.foodbot.chatbot.ChatSession;
import com.college.foodbot.chatbot.ChatbotEngine;
import com.college.foodbot.error.AppException;
import com.college.foodbot.error.ErrorKind;
import com.college.foodbot.error.ValidationException;
import com.college.foodbot.model.Cart;
import com.college.foodbot.model.Customer;
import com.college.foodbot.model.MenuItem;
import com.college.foodbot.model.Order;
import com.college.foodbot.model.OrderStatus;
import com.college.foodbot.service.CartService;
import com.college.foodbot.service.MenuService;
import com.college.foodbot.service.OrderService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * REST surface of the application.
 *
 * <p>Routes are grouped by resource and every failure funnels through one
 * exception mapper, so the API never leaks a stack trace to the browser.</p>
 */
public class ApiHandler implements HttpHandler {

    private final MenuService menu;
    private final CartService carts;
    private final OrderService orders;
    private final ChatbotEngine engine;

    public ApiHandler(MenuService menu, CartService carts, OrderService orders, ChatbotEngine engine) {
        this.menu = menu;
        this.carts = carts;
        this.orders = orders;
        this.engine = engine;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            HttpUtil.addCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                HttpUtil.sendNoContent(exchange);
                return;
            }

            String path = exchange.getRequestURI().getPath();

            if (path.equals("/api/health")) {
                handleHealth(exchange);
            } else if (path.equals("/api/menu")) {
                handleMenu(exchange);
            } else if (path.equals("/api/chat")) {
                handleChat(exchange);
            } else if (path.equals("/api/cart")) {
                handleCart(exchange);
            } else if (path.equals("/api/orders")) {
                handleOrders(exchange);
            } else if (path.startsWith("/api/orders/")) {
                handleOrderById(exchange, path.substring("/api/orders/".length()));
            } else {
                HttpUtil.sendError(exchange, 404, "NOT_FOUND", "Unknown endpoint " + path);
            }
        } catch (AppException e) {
            if (e.kind() == ErrorKind.INTERNAL) {
                System.err.println("Internal error: " + e.getMessage());
                e.printStackTrace();
                HttpUtil.sendError(exchange, 500, "INTERNAL", "Something went wrong on the server.");
            } else {
                HttpUtil.sendError(exchange, statusFor(e.kind()), e.kind().name(), e.getMessage());
            }
        } catch (IllegalArgumentException e) {
            HttpUtil.sendError(exchange, 400, "VALIDATION", e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e);
            e.printStackTrace();
            HttpUtil.sendError(exchange, 500, "INTERNAL", "Something went wrong on the server.");
        }
    }

    private void handleHealth(HttpExchange exchange) throws IOException {
        if (!HttpUtil.methodIs(exchange, "GET")) {
            methodNotAllowed(exchange, "GET");
            return;
        }
        HttpUtil.sendJson(exchange, 200,
                Map.of("status", "ok", "menuItems", menu.all().size()));
    }

    /**
     * Optional query parameters: {@code q}, {@code category}, {@code veg=true}
     * and {@code sort=price-asc|price-desc|rating}.
     */
    private void handleMenu(HttpExchange exchange) throws IOException {
        if (!HttpUtil.methodIs(exchange, "GET")) {
            methodNotAllowed(exchange, "GET");
            return;
        }
        List<MenuItem> items = menu.available();

        String query = HttpUtil.query(exchange, "q");
        if (query != null && !query.isBlank()) {
            items = menu.search(query).stream().filter(MenuItem::isAvailable).toList();
        }
        String category = HttpUtil.query(exchange, "category");
        if (category != null && !category.isBlank()) {
            String wanted = category.toLowerCase(Locale.ROOT);
            items = items.stream()
                    .filter(item -> item.getCategory().equalsIgnoreCase(wanted))
                    .toList();
        }
        String veg = HttpUtil.query(exchange, "veg");
        if ("true".equalsIgnoreCase(veg)) {
            items = items.stream().filter(MenuItem::isVegetarian).toList();
        }
        String sort = HttpUtil.query(exchange, "sort");
        if ("price-asc".equalsIgnoreCase(sort)) {
            items = items.stream().sorted(Comparator.comparingDouble(MenuItem::price)).toList();
        } else if ("price-desc".equalsIgnoreCase(sort)) {
            items = items.stream().sorted(Comparator.comparingDouble(MenuItem::price).reversed()).toList();
        } else if ("rating".equalsIgnoreCase(sort)) {
            items = items.stream().sorted(Comparator.comparingDouble(MenuItem::getRating).reversed()).toList();
        }

        HttpUtil.sendJson(exchange, 200, items.stream().map(MenuItemView::from).toList());
    }

    private void handleChat(HttpExchange exchange) throws IOException {
        if (!HttpUtil.methodIs(exchange, "POST")) {
            methodNotAllowed(exchange, "POST");
            return;
        }
        ChatRequest request = HttpUtil.readBody(exchange, ChatRequest.class);
        ChatReply reply = engine.respond(request.sessionId(), request.message());

        Cart cart = carts.cartFor(request.sessionId());
        String coupon = engine.session(request.sessionId())
                .map(ChatSession::getDiscountCode)
                .orElse(null);

        List<MenuItemView> items = reply.items() == null
                ? null
                : reply.items().stream().map(MenuItemView::from).toList();
        OrderView order = reply.order() == null ? null : OrderView.from(reply.order());
        List<OrderView> history = reply.orders() == null
                ? null
                : reply.orders().stream().map(OrderView::from).toList();

        HttpUtil.sendJson(exchange, 200,
                new ChatResponse(reply.message(), reply.suggestions(),
                        CartView.from(cart, coupon), items, order, history));
    }

    private void handleCart(HttpExchange exchange) throws IOException {
        if (HttpUtil.methodIs(exchange, "GET")) {
            String sessionId = HttpUtil.query(exchange, "sessionId");
            Cart cart = carts.cartFor(sessionId);
            HttpUtil.sendJson(exchange, 200, CartView.from(cart, couponFor(sessionId)));
            return;
        }
        if (HttpUtil.methodIs(exchange, "POST")) {
            CartMutation mutation = HttpUtil.readBody(exchange, CartMutation.class);
            requireItemId(mutation.itemId());
            Cart cart = carts.cartFor(mutation.sessionId());
            MenuItem item = menu.require(mutation.itemId());
            cart.add(item, Math.max(1, mutation.quantity()));
            HttpUtil.sendJson(exchange, 200, CartView.from(cart, couponFor(mutation.sessionId())));
            return;
        }
        if (HttpUtil.methodIs(exchange, "PATCH")) {
            CartMutation mutation = HttpUtil.readBody(exchange, CartMutation.class);
            requireItemId(mutation.itemId());
            Cart cart = carts.cartFor(mutation.sessionId());
            cart.setQuantity(mutation.itemId(), mutation.quantity());
            HttpUtil.sendJson(exchange, 200, CartView.from(cart, couponFor(mutation.sessionId())));
            return;
        }
        if (HttpUtil.methodIs(exchange, "DELETE")) {
            String sessionId = HttpUtil.query(exchange, "sessionId");
            String itemId = HttpUtil.query(exchange, "itemId");
            requireItemId(itemId);
            Cart cart = carts.cartFor(sessionId);
            cart.remove(itemId);
            HttpUtil.sendJson(exchange, 200, CartView.from(cart, couponFor(sessionId)));
            return;
        }
        methodNotAllowed(exchange, "GET, POST, PATCH, DELETE");
    }

    /** POST places an order; GET returns order history. */
    private void handleOrders(HttpExchange exchange) throws IOException {
        if (HttpUtil.methodIs(exchange, "GET")) {
            String sessionId = HttpUtil.query(exchange, "sessionId");
            String phone = HttpUtil.query(exchange, "phone");
            List<Order> found;
            if (sessionId != null && !sessionId.isBlank()) {
                found = orders.historyForSession(sessionId);
            } else if (phone != null && !phone.isBlank()) {
                found = orders.historyFor(phone);
            } else {
                found = orders.all();
            }
            HttpUtil.sendJson(exchange, 200, found.stream().map(OrderView::from).toList());
            return;
        }
        if (HttpUtil.methodIs(exchange, "POST")) {
            CheckoutRequest request = HttpUtil.readBody(exchange, CheckoutRequest.class);
            Cart cart = carts.cartFor(request.sessionId());
            Customer customer = new Customer(request.name(), request.phone(), request.address());
            Order order = orders.place(cart, customer, request.discountCode(), request.sessionId());
            HttpUtil.sendJson(exchange, 201, OrderView.from(order));
            return;
        }
        methodNotAllowed(exchange, "GET, POST");
    }

    private void handleOrderById(HttpExchange exchange, String rest) throws IOException {
        if (rest.isBlank()) {
            HttpUtil.sendError(exchange, 404, "NOT_FOUND", "Order id is required.");
            return;
        }
        if (rest.endsWith("/status")) {
            String id = rest.substring(0, rest.length() - "/status".length());
            if (HttpUtil.methodIs(exchange, "GET")) {
                HttpUtil.sendJson(exchange, 200, OrderStatusView.from(orders.require(id)));
                return;
            }
            if (HttpUtil.methodIs(exchange, "POST")) {
                StatusUpdateRequest update = HttpUtil.readBody(exchange, StatusUpdateRequest.class);
                OrderStatus target;
                try {
                    target = OrderStatus.valueOf(String.valueOf(update.status()).trim().toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) {
                    throw new ValidationException("Unknown order status: " + update.status());
                }
                HttpUtil.sendJson(exchange, 200,
                        OrderStatusView.from(orders.setStatus(id, target)));
                return;
            }
            methodNotAllowed(exchange, "GET, POST");
            return;
        }
        if (rest.endsWith("/advance")) {
            if (!requireMethod(exchange, "POST")) {
                return;
            }
            String id = rest.substring(0, rest.length() - "/advance".length());
            HttpUtil.sendJson(exchange, 200, OrderView.from(orders.advance(id)));
            return;
        }
        if (rest.endsWith("/cancel")) {
            if (!requireMethod(exchange, "POST")) {
                return;
            }
            String id = rest.substring(0, rest.length() - "/cancel".length());
            HttpUtil.sendJson(exchange, 200, OrderView.from(orders.cancel(id)));
            return;
        }
        if (!requireMethod(exchange, "GET")) {
            return;
        }
        HttpUtil.sendJson(exchange, 200, OrderView.from(orders.require(rest)));
    }

    private String couponFor(String sessionId) {
        return engine.session(sessionId).map(ChatSession::getDiscountCode).orElse(null);
    }

    private static void requireItemId(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            throw new ValidationException("itemId is required.");
        }
    }

    private boolean requireMethod(HttpExchange exchange, String expected) throws IOException {
        if (!HttpUtil.methodIs(exchange, expected)) {
            methodNotAllowed(exchange, expected);
            return false;
        }
        return true;
    }

    private void methodNotAllowed(HttpExchange exchange, String allowed) {
        exchange.getResponseHeaders().set("Allow", allowed);
        HttpUtil.sendError(exchange, 405, "METHOD_NOT_ALLOWED",
                "Use " + allowed + " for this endpoint.");
    }

    private static int statusFor(ErrorKind kind) {
        return switch (kind) {
            case VALIDATION -> 400;
            case NOT_FOUND -> 404;
            case CONFLICT -> 409;
            case INTERNAL -> 500;
        };
    }
}
