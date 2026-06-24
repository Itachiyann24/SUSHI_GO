package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.service.LobbyService;
import org.sushi.server.service.SpielService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.model.SpielSession;
import org.sushi.util.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Handler fuer den Spielstatus.
 * Verarbeitet GET-Anfragen an /spiel/status
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class SpielStatusHandler implements HttpHandler {

    private final LobbyService lobbyService;

    public SpielStatusHandler(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Nur GET erlaubt
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            // Query-Parameter parsen
            String query = exchange.getRequestURI().getQuery();
            String raumName = parseRaumName(query);

            if (raumName == null || raumName.isEmpty()) {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Raumname fehlt")), 400);
                return;
            }

            // SpielService ueber LobbyService holen
            SpielService spielService = lobbyService.getSpielService();

            // Pruefen ob Session aktiv ist
            if (!spielService.isSessionActive(raumName)) {
                // Kein aktives Spiel - leeren Status zurueckgeben
                SpielStatusDTO statusDTO = new SpielStatusDTO(
                        "NO_GAME",
                        0,
                        0,
                        0,
                        Map.of(),
                        null
                );
                sendResponse(exchange, Json.toJson(statusDTO), 200);
                return;
            }

            // Session holen
            SpielSession session = spielService.getSessionByName(raumName);
            if (session == null) {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Session nicht gefunden")), 404);
                return;
            }

            // Spielstatus erstellen
            String status = session.getSpielStatus();
            int runde = session.getAktuelleRunde();
            int zug = session.getAktuellerZug();

            // Gewaehlte Karten fuer Enthuellung abrufen
            Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();

            // Pruefen ob alle gewaehlt haben (fuer REVEAL Status)
            if ("REVEAL".equals(status) && karten.isEmpty()) {
                // Wenn keine Karten fuer Enthuellung vorhanden, aber Status REVEAL ist
                // Dann versuchen wir die aktuellen Karten zu holen
                karten = spielService.getGewaehlteKarten(raumName);
                if (karten.isEmpty()) {
                    // Wenn immer noch keine Karten, auf WAITING zuruecksetzen
                    status = "WAITING";
                }
            }

            // Pruefen ob das Spiel beendet ist (alle Runden gespielt)
            if (session.istRundeBeendet() && runde >= 3) {
                status = "GAME_END";
            }

            // DTO erstellen
            SpielStatusDTO statusDTO = new SpielStatusDTO(
                    status,
                    runde,
                    zug,
                    0,  // Eigene Punkte werden client-seitig verwaltet
                    karten != null ? karten : Map.of(),
                    null  // Gewinner wird am Ende ermittelt
            );

            sendResponse(exchange, Json.toJson(statusDTO), 200);

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, Json.toJson(new ErrorResponse("Serverfehler: " + e.getMessage())), 500);
        }
    }

    /**
     * Extrahiert den Raumnamen aus dem Query-String.
     *
     * @param query Der Query-String (z.B. "raumName=SushiMasters")
     * @return Der Raumname oder null
     */
    private String parseRaumName(String query) {
        if (query == null) {
            return null;
        }
        for (String part : query.split("&")) {
            String[] kv = part.split("=");
            if (kv.length == 2 && kv[0].equals("raumName")) {
                return kv[1];
            }
        }
        return null;
    }

    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}