package com.college.foodbot.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

/**
 * Serves the frontend from {@code src/main/resources/static}.
 *
 * <p>Loading through the classpath means the same code works from an IDE, from
 * {@code mvn exec:java} and from the packaged jar.</p>
 */
public class StaticHandler implements HttpHandler {

    private static final Map<String, String> CONTENT_TYPES = Map.ofEntries(
            Map.entry("html", "text/html; charset=utf-8"),
            Map.entry("css", "text/css; charset=utf-8"),
            Map.entry("js", "application/javascript; charset=utf-8"),
            Map.entry("json", "application/json; charset=utf-8"),
            Map.entry("svg", "image/svg+xml"),
            Map.entry("png", "image/png"),
            Map.entry("jpg", "image/jpeg"),
            Map.entry("jpeg", "image/jpeg"),
            Map.entry("ico", "image/x-icon"),
            Map.entry("woff2", "font/woff2"),
            Map.entry("txt", "text/plain; charset=utf-8"));

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!HttpUtil.methodIs(exchange, "GET")) {
            HttpUtil.sendError(exchange, 405, "METHOD_NOT_ALLOWED", "Use GET for static files.");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        if (path == null || path.isEmpty() || path.equals("/")) {
            path = "/index.html";
        }
        if (path.contains("..")) {
            HttpUtil.sendError(exchange, 400, "BAD_REQUEST", "Invalid path.");
            return;
        }

        byte[] bytes = load(path);
        if (bytes == null && !path.contains(".")) {
            // Single-page app fallback.
            path = "/index.html";
            bytes = load(path);
        }
        if (bytes == null) {
            HttpUtil.sendError(exchange, 404, "NOT_FOUND", "File not found: " + path);
            return;
        }

        exchange.getResponseHeaders().set("Content-Type", contentType(path));
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private byte[] load(String path) throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/static" + path)) {
            return in == null ? null : in.readAllBytes();
        }
    }

    private static String contentType(String path) {
        int dot = path.lastIndexOf('.');
        String extension = dot < 0 ? "" : path.substring(dot + 1).toLowerCase();
        return CONTENT_TYPES.getOrDefault(extension, "application/octet-stream");
    }
}
