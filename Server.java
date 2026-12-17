
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Server {

    private static final int PORT = 8080;
    private static final int MAX_BODY_SIZE = 10000;

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT), 0);

        server.createContext("/", Server::handleRequest);

        server.start();

        System.out.println("Server started successfully!");
        System.out.println("Open http://localhost:8080/register.html");
    }

    private static void handleRequest(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {

            // GET request: Search student
            if (path.equals("/student")) {

                if (!method.equals("GET")) {
                    sendHtml(exchange, 405,
                            "405 - Method Not Allowed");
                    return;
                }

                Map<String, String> params =
                        parseFormData(exchange.getRequestURI().getRawQuery());

                String id = params.getOrDefault("id", "").trim();

                if (id.isEmpty()) {
                    sendHtml(exchange, 400,
                            "400 - Student ID is required");
                    return;
                }

                sendHtml(exchange, 200,
                        "<h1>Student Search Successful</h1>"
                        + "<p>Received Student ID: "
                        + escapeHtml(id) + "</p>");

                return;
            }

            // POST request: Register student
            if (path.equals("/register")) {

                if (!method.equals("POST")) {
                    sendHtml(exchange, 405,
                            "405 - Method Not Allowed");
                    return;
                }

                byte[] body = exchange.getRequestBody()
                        .readNBytes(MAX_BODY_SIZE + 1);

                if (body.length > MAX_BODY_SIZE) {
                    sendHtml(exchange, 413,
                            "413 - Request Body Too Large");
                    return;
                }

                String requestBody = new String(
                        body, StandardCharsets.UTF_8);

                Map<String, String> data =
                        parseFormData(requestBody);

                String name = data.getOrDefault("name", "").trim();
                String email = data.getOrDefault("email", "").trim();
                String phone = data.getOrDefault("phone", "").trim();
                String studentId =
                        data.getOrDefault("studentId", "").trim();
                String course = data.getOrDefault("course", "").trim();

                // Server-side validation
                if (name.isEmpty() || name.length() > 80
                        || email.isEmpty()
                        || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                        || studentId.isEmpty()
                        || !studentId.matches("[A-Za-z0-9-]{3,20}")
                        || !course.matches("CSE|IT|ECE")
                        || (!phone.isEmpty()
                        && !phone.matches("[0-9+()\\- ]{7,20}"))) {

                    sendHtml(exchange, 400,
                            "<h1>400 - Invalid Form Data</h1>"
                            + "<p>Please enter valid student details.</p>");
                    return;
                }

                sendHtml(exchange, 201,
                        "<h1>Registration Successful!</h1>"
                        + "<p>Name: " + escapeHtml(name) + "</p>"
                        + "<p>Email: " + escapeHtml(email) + "</p>"
                        + "<p>Student ID: " + escapeHtml(studentId) + "</p>"
                        + "<p>Course: " + escapeHtml(course) + "</p>");

                return;
            }

            // Serve HTML and CSS pages
            if (method.equals("GET")) {

                Map<String, String> pages = Map.of(
                        "/", "index.html",
                        "/index.html", "index.html",
                        "/students.html", "students.html",
                        "/register.html", "register.html",
                        "/style.css", "style.css"
                );

                if (pages.containsKey(path)) {

                    String file = pages.get(path);
                    byte[] content = Files.readAllBytes(Path.of(file));

                    String contentType = file.endsWith(".css")
                            ? "text/css; charset=UTF-8"
                            : "text/html; charset=UTF-8";

                    exchange.getResponseHeaders().set(
                            "Content-Type", contentType);

                    exchange.sendResponseHeaders(200, content.length);
                    exchange.getResponseBody().write(content);
                    exchange.close();

                    return;
                }
            }

            // Unknown URL
            sendHtml(exchange, 404,
                    "<h1>404 - Page Not Found</h1>"
                    + "<p>The requested resource does not exist.</p>");

        } catch (IllegalArgumentException e) {

            sendHtml(exchange, 400,
                    "400 - Invalid Request Data");
        }
    }

    // Convert URL parameters into a Map
    private static Map<String, String> parseFormData(String rawData) {

        Map<String, String> data = new HashMap<>();

        if (rawData == null || rawData.isEmpty()) {
            return data;
        }

        for (String pair : rawData.split("&")) {

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8);

            String value = parts.length > 1
                    ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                    : "";

            data.put(key, value);
        }

        return data;
    }

    // Prevent HTML injection in displayed values
    private static String escapeHtml(String value) {

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    // Send HTTP response to browser
    private static void sendHtml(
            HttpExchange exchange, int status, String message)
            throws IOException {

        String html = "<!DOCTYPE html><html lang='en'>"
                + "<head><meta charset='UTF-8'>"
                + "<title>Server Response</title></head>"
                + "<body>" + message + "</body></html>";

        byte[] response = html.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8");

        exchange.getResponseHeaders().set(
                "Cache-Control", "no-store");

        exchange.sendResponseHeaders(status, response.length);

        exchange.getResponseBody().write(response);
        exchange.close();
    }
}
