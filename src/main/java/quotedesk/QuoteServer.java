package quotedesk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;

/** Demo system under test, so results never depend on an external site. */
public final class QuoteServer {
    private static final ObjectMapper JSON = new ObjectMapper();

    private final Map<String, List<Map<String, Object>>> sessions = new ConcurrentHashMap<>();
    private final HttpServer server;

    /** Port 0 asks the OS for a free port. */
    public QuoteServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/", this::handle);
        server.start();
    }

    public String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    public void stop() {
        server.stop(0);
    }

    static String validate(String name, int age, int cover) {
        if (name.isBlank()) return "Customer name is required";
        if (age < 18 || age > 70) return "Age must be 18 to 70";
        if (cover < 10_000 || cover > 1_000_000) return "Cover must be 10000 to 1000000";
        return null;
    }

    static long premium(int age, int cover) {
        double base = cover / 1000.0 * 2;
        return Math.round(age >= 50 ? base * 1.5 : base);
    }

    private void handle(HttpExchange http) throws IOException {
        String route = http.getRequestMethod() + " " + http.getRequestURI().getPath();
        switch (route) {
            case "GET /" -> page(http);
            case "POST /api/login" -> login(http);
            case "GET /api/quotes", "POST /api/quotes" -> quotes(http);
            default -> send(http, 404, Map.of("error", "Not found"));
        }
    }

    private void page(HttpExchange http) throws IOException {
        try (var html = QuoteServer.class.getResourceAsStream("/index.html")) {
            send(http, 200, "text/html", html.readAllBytes());
        }
    }

    private void login(HttpExchange http) throws IOException {
        JsonNode body = JSON.readTree(http.getRequestBody());
        if (!"demo".equals(body.path("username").asText()) || !"demo-pass".equals(body.path("password").asText())) {
            send(http, 401, Map.of("error", "Wrong username or password"));
            return;
        }
        String token = UUID.randomUUID().toString();
        sessions.put(token, new CopyOnWriteArrayList<>());
        send(http, 200, Map.of("token", token));
    }

    private void quotes(HttpExchange http) throws IOException {
        String auth = http.getRequestHeaders().getFirst("Authorization");
        List<Map<String, Object>> quotes = auth == null ? null : sessions.get(auth.replace("Bearer ", ""));
        if (quotes == null) {
            send(http, 401, Map.of("error", "Sign in first"));
            return;
        }
        if (http.getRequestMethod().equals("GET")) {
            send(http, 200, quotes);
            return;
        }
        JsonNode body = JSON.readTree(http.getRequestBody());
        String name = body.path("name").asText();
        int age = body.path("age").asInt();
        int cover = body.path("cover").asInt();
        String error = validate(name, age, cover);
        if (error != null) {
            send(http, 422, Map.of("error", error));
            return;
        }
        Map<String, Object> quote = Map.of("id", UUID.randomUUID().toString(),
                "name", name, "age", age, "cover", cover, "premium", premium(age, cover));
        quotes.add(quote);
        send(http, 201, quote);
    }

    private static void send(HttpExchange http, int status, Object body) throws IOException {
        send(http, status, "application/json", JSON.writeValueAsBytes(body));
    }

    private static void send(HttpExchange http, int status, String type, byte[] body) throws IOException {
        http.getResponseHeaders().set("Content-Type", type);
        http.sendResponseHeaders(status, body.length);
        try (var out = http.getResponseBody()) {
            out.write(body);
        }
    }
}
