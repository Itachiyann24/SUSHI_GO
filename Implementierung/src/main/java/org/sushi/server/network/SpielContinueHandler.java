package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.SpielController;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.util.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Handler fuer die Anfrage zum Fortsetzen des Spiels nach der REVEAL-Phase.
 * Verarbeitet POST-Anfragen an /spiel/continue
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class SpielContinueHandler implements HttpHandler {

    private final SpielController spielController;

    public SpielContinueHandler(SpielController spielController) {
        this.spielController = spielController;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("SpielContinue Request: " + body);

            String response = spielController.continueSpiel(body);

            exchange.getResponseHeaders().set("Content-Type", "application/json");
            byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();

        } catch (Exception e) {
            System.err.println("Fehler in SpielContinueHandler: " + e.getMessage());
            e.printStackTrace();
            String error = Json.toJson(new ErrorResponse("Serverfehler: " + e.getMessage()));
            byte[] errorBytes = error.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(500, errorBytes.length);
            exchange.getResponseBody().write(errorBytes);
            exchange.close();
        }
    }
}