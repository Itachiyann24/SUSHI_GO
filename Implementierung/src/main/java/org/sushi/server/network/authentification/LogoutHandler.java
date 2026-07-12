package org.sushi.server.network.authentification;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.AuthController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * HTTP-Handler zur Verarbeitung von Logout-Anfragen.
 *
 * @author SEP Gruppe 06
 */
public class LogoutHandler implements HttpHandler {

    private final AuthController authController;

    public LogoutHandler(AuthController authController) {
        this.authController = authController;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String response = authController.logout(requestBody);
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, responseBytes.length);
        exchange.getResponseBody().write(responseBytes);
        exchange.close();
    }
}
