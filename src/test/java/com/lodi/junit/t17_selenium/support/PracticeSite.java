package com.lodi.junit.t17_selenium.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * Serves the pages in src/test/resources/site on {@code http://127.0.0.1:<free port>/}.
 *
 * <p>Why a local site: public demo sites go offline, change their HTML, add bot checks or rate
 * limits, and need the internet. A site that ships with the tests behaves the same on every
 * laptop and CI run. It uses the JDK's built-in HTTP server, so there is no extra dependency.
 */
public final class PracticeSite implements AutoCloseable {

    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8");

    private final HttpServer server;

    private PracticeSite(HttpServer server) {
        this.server = server;
    }

    /** Starts the server on a free port (port 0 lets the OS choose, so runs never clash). */
    public static PracticeSite start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            server.createContext("/", PracticeSite::serve);
            server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
            server.start();
            return new PracticeSite(server);
        } catch (IOException e) {
            throw new IllegalStateException("Could not start the practice site", e);
        }
    }

    /** Full URL of a page, for example {@code url("login.html")}. */
    public String url(String page) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/" + page;
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private static void serve(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }
        try (exchange; InputStream page = path.contains("..") ? null
                : PracticeSite.class.getResourceAsStream("/site" + path)) {
            if (page == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            byte[] body = page.readAllBytes();
            String extension = path.substring(path.lastIndexOf('.') + 1);
            exchange.getResponseHeaders().set("Content-Type", TYPES.getOrDefault(extension, "application/octet-stream"));
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        }
    }
}
