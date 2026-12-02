package com.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class App {

    public static double add(double a, double b) {
        return a + b;
    }

    public static double subtract(double a, double b) {
        return a - b;
    }

    public static double multiply(double a, double b) {
        return a * b;
    }

    public static double divide(double a, double b) {
        if (b == 0.0) {
            throw new IllegalArgumentException("Division by zero is not allowed");
        }
        return a / b;
    }

    public static void main(String[] args) throws IOException {
        int port = 8081;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", App::handleRequest);
        server.start();
        System.out.println("Java Calculator API started on port " + port);
    }

    private static void handleRequest(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "Only GET requests are supported");
            return;
        }

        if ("/".equals(path) || "/health".equals(path)) {
            sendResponse(exchange, 200, "Java Calculator API is running");
            return;
        }

        try {
            Map<String, String> parameters =
                    parseQuery(exchange.getRequestURI().getRawQuery());
            double a = Double.parseDouble(parameters.get("a"));
            double b = Double.parseDouble(parameters.get("b"));

            double result;
            switch (path) {
                case "/add":
                    result = add(a, b);
                    break;
                case "/subtract":
                    result = subtract(a, b);
                    break;
                case "/multiply":
                    result = multiply(a, b);
                    break;
                case "/divide":
                    result = divide(a, b);
                    break;
                default:
                    sendResponse(exchange, 404, "Endpoint not found");
                    return;
            }

            sendResponse(exchange, 200, Double.toString(result));
        } catch (IllegalArgumentException | NullPointerException exception) {
            sendResponse(exchange, 400, "Provide valid numeric query parameters a and b");
        }
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> parameters = new HashMap<>();
        if (query == null || query.isBlank()) {
            return parameters;
        }

        for (String pair : query.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                parameters.put(key, value);
            }
        }
        return parameters;
    }

    private static void sendResponse(
            HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(responseBytes);
        }
    }
}
