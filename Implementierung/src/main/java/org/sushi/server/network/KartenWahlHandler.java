package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.SpielController;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.util.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * HTTP-Handler fuer die Kartenwahl eines Spielers.
 *
 * @author SEP Gruppe 06
 * @version 3.0 - Mit erweiterten Debug-Logs
 */
public class KartenWahlHandler implements HttpHandler {

    private final SpielController spielController;

    public KartenWahlHandler(SpielController spielController) {
        this.spielController = spielController;
        System.out.println("✅ KartenWahlHandler initialisiert");
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // 🔥🔥🔥 CE LOG DOIT S'AFFICHER À CHAQUE REQUÊTE
        System.out.println("🔥🔥🔥🔥🔥 [KartenWahlHandler] handle() A ETE APPELE !!! 🔥🔥🔥🔥🔥");
        System.out.println("📌 [KartenWahlHandler] Methode: " + exchange.getRequestMethod());
        System.out.println("📌 [KartenWahlHandler] Pfad: " + exchange.getRequestURI().getPath());
        System.out.println("📌 [KartenWahlHandler] Remote: " + exchange.getRemoteAddress());

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            System.err.println("❌ [SERVER] Method not allowed: " + exchange.getRequestMethod());
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("=== 📥 [SERVER] KARTENWAHL EMPFANGEN ===");
            System.out.println("📦 [SERVER] Request Body: " + body);

            if (body == null || body.trim().isEmpty()) {
                System.err.println("❌ [SERVER] Body ist leer!");
                sendResponse(exchange, Json.toJson(new ErrorResponse("Body ist leer")), 400);
                return;
            }

            if (!body.trim().startsWith("{") || !body.trim().endsWith("}")) {
                System.err.println("❌ [SERVER] Body ist kein gültiges JSON!");
                sendResponse(exchange, Json.toJson(new ErrorResponse("Ungültiges JSON-Format")), 400);
                return;
            }

            if (spielController == null) {
                System.err.println("❌ [SERVER] spielController IST NULL !");
                sendResponse(exchange, Json.toJson(new ErrorResponse("Interner Serverfehler")), 500);
                return;
            }

            System.out.println("🚀 [SERVER] Rufe spielController.waehleKarte() auf...");
            String response = spielController.waehleKarte(body);
            System.out.println("📤 [SERVER] Controller Antwort: " + response);

            sendResponse(exchange, response, 200);

        } catch (Exception e) {
            System.err.println("❌ [SERVER] Fehler in KartenWahlHandler: " + e.getMessage());
            e.printStackTrace();
            sendResponse(exchange, Json.toJson(new ErrorResponse("Interner Serverfehler: " + e.getMessage())), 500);
        }
    }

    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
        System.out.println("✅ [SERVER] Antwort gesendet (Status: " + statusCode + ")");
    }
}