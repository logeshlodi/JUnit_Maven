package io.github.logeshlodi.junit5.lesson17_selenium.support;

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
 * Where the browser tests find their pages: the live practice site (default) or the local copies
 * in src/test/resources/site.
 *
 * <p>Dec 2026: the browser tests used to open only the local copies, so they never showed whether
 * the lessons still work on a real site. Now {@link #url(String)} returns the live page each copy
 * stands in for (see {@link #LIVE}), and {@code -Dpractice.site=local} (or the
 * {@code PRACTICE_SITE=local} environment variable) serves the copies instead, on
 * {@code http://127.0.0.1:<free port>/}. The copies follow the live pages' ids and texts, so the
 * page objects and the expected messages are the same in both modes.
 *
 * <p>Why keep a local copy at all: public demo sites go offline, change their HTML, add bot checks
 * or rate limits, and need the internet. The fast CI jobs and offline laptops use the copies; a
 * separate CI job runs the same tests on the live pages. The local server is the JDK's built-in
 * HTTP server, so there is no extra dependency.
 *
 * <p>Dec 2026, topic 23 (every common web control): {@link #page(String, String)} takes the live
 * address and the local copy together, the copies sit in one folder per site
 * ({@code theinternet/}, {@code seleniumdev/}, {@code jqueryui/}, {@code letcode/}), and pages
 * named {@code basic_auth} ask for the demo login {@code admin} / {@code admin}.
 */
public final class PracticeSite implements AutoCloseable {

    /** The live page behind each local copy. */
    static final Map<String, String> LIVE = Map.of(
            "login.html", "https://the-internet.herokuapp.com/login",
            "dynamic-loading.html", "https://the-internet.herokuapp.com/dynamic_loading/2",
            "web-form.html", "https://www.selenium.dev/selenium/web/web-form.html",
            "index.html", "https://the-internet.herokuapp.com/");

    private static final Map<String, String> TYPES = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8",
            "txt", "text/plain; charset=utf-8",
            "png", "image/png",
            "jpg", "image/jpeg");

    /** "admin:admin" in Base64: the demo login the-internet.herokuapp.com/basic_auth prints. */
    private static final String BASIC_AUTH = "Basic YWRtaW46YWRtaW4=";

    /** {@code null} in live mode: nothing is served locally then. */
    private final HttpServer server;

    private PracticeSite(HttpServer server) {
        this.server = server;
    }

    /** {@code true} unless {@code practice.site} / {@code PRACTICE_SITE} says {@code local}. */
    public static boolean isLive() {
        String mode = Browser.setting("practice.site", "PRACTICE_SITE", "live");
        return switch (mode.toLowerCase(java.util.Locale.ROOT)) {
            case "live" -> true;
            case "local" -> false;
            default -> throw new IllegalArgumentException(
                    "Unknown practice.site '" + mode + "'. Use live or local.");
        };
    }

    /**
     * Live mode: no server. Local mode: starts the server on a free port (port 0 lets the OS
     * choose, so runs never clash).
     */
    public static PracticeSite start() {
        if (isLive()) {
            return new PracticeSite(null);
        }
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

    /** Full URL of a page, for example {@code url("login.html")}: the live page, or the local copy. */
    public String url(String page) {
        if (server == null) {
            String live = LIVE.get(page);
            if (live == null) {
                throw new IllegalArgumentException("No live page is known for '" + page + "'; add it to PracticeSite.LIVE");
            }
            return live;
        }
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/" + page;
    }

    /**
     * Topic 23: the live address, or the local copy {@code localCopy} (a path under
     * src/test/resources/site, for example {@code "theinternet/checkboxes.html"}) in local mode.
     * Each example names both, so no map entry is needed.
     */
    public String page(String liveUrl, String localCopy) {
        return server == null ? liveUrl : "http://127.0.0.1:" + server.getAddress().getPort() + "/" + localCopy;
    }

    @Override
    public void close() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static void serve(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }
        if (path.contains("basic_auth") && !BASIC_AUTH.equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
            // Topic 23: the copy of the-internet's basic_auth page asks for its demo login, like the live site.
            exchange.getResponseHeaders().set("WWW-Authenticate", "Basic realm=\"Restricted Area\"");
            exchange.sendResponseHeaders(401, -1);
            exchange.close();
            return;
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
