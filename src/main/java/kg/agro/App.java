package kg.agro;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import kg.agro.AgroRepository.ApiException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public final class App {
    private final AgroRepository repository = new AgroRepository();
    private final Path publicDir;

    private App(Path publicDir) {
        this.publicDir = publicDir.toAbsolutePath().normalize();
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8090;
        Path publicDir = Path.of("public");
        App app = new App(publicDir);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", app::handle);
        server.setExecutor(null);
        server.start();

        System.out.println("AgroKG running at http://localhost:" + port);
        System.out.println("Static files: " + publicDir.toAbsolutePath().normalize());
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            addCors(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                send(exchange, 204, "", "text/plain; charset=utf-8");
                return;
            }

            String path = exchange.getRequestURI().getPath();
            if (path.startsWith("/api/")) {
                handleApi(exchange, path);
                return;
            }
            serveStatic(exchange, path);
        } catch (ApiException ex) {
            sendJson(exchange, ex.status(), Json.object("error", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, Json.object("error", ex.getMessage()));
        } catch (Exception ex) {
            sendJson(exchange, 500, Json.object("error", "Internal server error"));
        } finally {
            exchange.close();
        }
    }

    private void handleApi(HttpExchange exchange, String path) throws IOException {
        String method = exchange.getRequestMethod();
        Map<String, String> query = queryParams(exchange.getRequestURI());

        if ("GET".equals(method) && "/api/health".equals(path)) {
            sendJson(exchange, 200, Json.object(
                    "status", "UP",
                    "service", "agrokg-mvp",
                    "time", Instant.now().toString()
            ));
            return;
        }

        if ("GET".equals(method) && "/api/summary".equals(path)) {
            sendJson(exchange, 200, repository.summaryJson());
            return;
        }

        if ("GET".equals(method) && "/api/farmers".equals(path)) {
            sendJson(exchange, 200, repository.farmersJson(query));
            return;
        }

        if ("POST".equals(method) && "/api/farmers".equals(path)) {
            AgroRepository.Farmer farmer = repository.createFarmer(Json.parseObject(readBody(exchange)));
            sendJson(exchange, 201, farmer.toJson());
            return;
        }

        if ("GET".equals(method) && "/api/fields".equals(path)) {
            sendJson(exchange, 200, repository.fieldsJson(query));
            return;
        }

        if ("POST".equals(method) && "/api/fields".equals(path)) {
            Map<String, String> body = Json.parseObject(readBody(exchange));
            AgroRepository.FieldPlot field = repository.createField(body);
            sendJson(exchange, 201, repository.fieldJson(field));
            return;
        }

        if ("GET".equals(method) && "/api/listings".equals(path)) {
            sendJson(exchange, 200, repository.listingsJson(query));
            return;
        }

        if ("POST".equals(method) && "/api/listings".equals(path)) {
            AgroRepository.MarketListing listing = repository.createListing(Json.parseObject(readBody(exchange)));
            sendJson(exchange, 201, listing.toJson());
            return;
        }

        if ("GET".equals(method) && "/api/weather/recommendations".equals(path)) {
            sendJson(exchange, 200, repository.recommendationsJson(query));
            return;
        }

        sendJson(exchange, 404, Json.object("error", "Endpoint not found"));
    }

    private void serveStatic(HttpExchange exchange, String requestPath) throws IOException {
        String cleanPath = requestPath.equals("/") ? "/index.html" : requestPath;
        Path target = publicDir.resolve(cleanPath.substring(1)).normalize();
        if (!target.startsWith(publicDir) || !Files.exists(target) || Files.isDirectory(target)) {
            send(exchange, 404, "Not found", "text/plain; charset=utf-8");
            return;
        }

        String contentType = contentType(target);
        byte[] bytes = Files.readAllBytes(target);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private String contentType(Path file) throws IOException {
        String name = file.getFileName().toString().toLowerCase();
        if (name.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (name.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (name.endsWith(".js")) {
            return "application/javascript; charset=utf-8";
        }
        if (name.endsWith(".png")) {
            return "image/png";
        }
        String detected = Files.probeContentType(file);
        return detected == null ? "application/octet-stream" : detected;
    }

    private String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private Map<String, String> queryParams(URI uri) {
        Map<String, String> params = new LinkedHashMap<>();
        String query = uri.getRawQuery();
        if (query == null || query.isBlank()) {
            return params;
        }
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = decode(parts[0]);
            String value = parts.length > 1 ? decode(parts[1]) : "";
            params.put(key, value);
        }
        return params;
    }

    private String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        send(exchange, status, json, "application/json; charset=utf-8");
    }

    private void send(HttpExchange exchange, int status, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
