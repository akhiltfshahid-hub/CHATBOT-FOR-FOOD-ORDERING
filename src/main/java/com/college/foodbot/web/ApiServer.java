package com.college.foodbot.web;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Wraps the JDK {@link HttpServer}.
 *
 * <p>Requests are handled on a virtual-thread-per-task executor, so a slow disk
 * write or many concurrent chats never block each other.</p>
 */
public class ApiServer {

    private final HttpServer server;
    private final int port;

    public ApiServer(int port, HttpHandler api, HttpHandler staticFiles) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.server.createContext("/api", api);
        this.server.createContext("/", staticFiles);
        this.server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        this.port = this.server.getAddress().getPort();
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    /** The actual bound port (useful when constructed with port 0). */
    public int port() {
        return port;
    }
}
