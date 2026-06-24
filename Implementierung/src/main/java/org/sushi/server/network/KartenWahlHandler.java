package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.SpielController;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.util.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Handler fuer die Kartenwahl eines Spielers.
 * Verarbeitet POST-Anfragen an /spiel/waehleKarte
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class KartenWahlHandler implements HttpHandler {

    private final SpielController spielController;

    public KartenWahlHandler(SpielController spielController) {
        this.spielController = spielController;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Nur POST erlaubt
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            // Request-Body lesen
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("=== KARTENWAHL EMPFANGEN ===");
            System.out.println("Request Body: " + body);

            // Delegue au SpielController
            String response = spielController.waehleKarte(body);
            System.out.println("Antwort: " + response);

            sendResponse(exchange, response, 200);

        } catch (Exception e) {
            System.err.println("Fehler in KartenWahlHandler: " + e.getMessage());
            e.printStackTrace();
            sendResponse(exchange, Json.toJson(new ErrorResponse("Serverfehler: " + e.getMessage())), 500);
        }
    }

    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
