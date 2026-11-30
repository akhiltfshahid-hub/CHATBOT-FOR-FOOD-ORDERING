package com.college.foodbot.web;

import com.college.foodbot.api.ApiError;
import com.college.foodbot.error.ValidationException;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** Small HTTP helpers: JSON responses, CORS, query parsing and body limits. */
public final class HttpUtil {

    private static final int MAX_BODY_BYTES = 1_048_576; // 1 MB

    private HttpUtil() {
    }

    public static void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PATCH, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    public static void sendJson(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = Json.toBytes(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    public static void sendError(HttpExchange exchange, int status, String code, String message) {
        try {
            sendJson(exchange, status, new ApiError(code, message));
        } catch (IOException ignored) {
            // The client disconnected; nothing useful left to do.
        }
    }

    public static void sendNoContent(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
    }

    public static <T> T readBody(HttpExchange exchange, Class<T> type) {
        byte[] bytes;
        try {
            bytes = exchange.getRequestBody().readNBytes(MAX_BODY_BYTES + 1);
        } catch (IOException e) {
            throw new ValidationException("Could not read the request body.");
        }
        if (bytes.length == 0) {
            throw new ValidationException("Request body is required.");
        }
        if (bytes.length > MAX_BODY_BYTES) {
            throw new ValidationException("Request body is too large.");
        }
        try {
            return Json.fromBytes(bytes, type);
        } catch (IOException e) {
            throw new ValidationException("Malformed JSON body.");
        }
    }

    /** @return the decoded query parameter, or {@code null} when absent. */
    public static String query(HttpExchange exchange, String name) {
        String raw = exchange.getRequestURI().getRawQuery();
        if (raw == null || raw.isBlank()) {
            return null;
        }
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            String key = eq < 0 ? pair : pair.substring(0, eq);
            if (key.equals(name)) {
                String value = eq < 0 ? "" : pair.substring(eq + 1);
                return URLDecoder.decode(value, StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    public static boolean methodIs(HttpExchange exchange, String expected) {
        return expected.equalsIgnoreCase(exchange.getRequestMethod());
    }
}
