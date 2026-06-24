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
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Handler fuer den Spielstatus.
 * Verarbeitet GET-Anfragen an /spiel/status
 *
 * @author SEP Gruppe 06
 * @version 2.0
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
            String raumName = extractQueryParam(query, "raumName");
            String spielerName = extractQueryParam(query, "spielerName");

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
                        null,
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

            // Wenn spielerName vorhanden ist, den Status mit Spielerdaten holen
            if (spielerName != null && !spielerName.isEmpty()) {
                SpielStatusDTO statusDTO = spielService.getSpielStatus(raumName, spielerName);
                sendResponse(exchange, Json.toJson(statusDTO), 200);
                return;
            }

            // Fallback: Allgemeiner Status ohne Spielerdaten
            String status = session.getSpielStatus();
            int runde = session.getAktuelleRunde();
            int zug = session.getAktuellerZug();

            Map<String, String> karten = session.getGewaehlteKartenFuerEnthuellung();

            if ("REVEAL".equals(status) && karten.isEmpty()) {
                karten = spielService.getGewaehlteKarten(raumName);
                if (karten.isEmpty()) {
                    status = "WAITING";
                }
            }

            if (session.istRundeBeendet() && runde >= 3) {
                status = "GAME_END";
            }

            SpielStatusDTO statusDTO = new SpielStatusDTO(
                    status,
                    runde,
                    zug,
                    0,
                    karten != null ? karten : Map.of(),
                    null,
                    null
            );

            sendResponse(exchange, Json.toJson(statusDTO), 200);

        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, Json.toJson(new ErrorResponse("Serverfehler: " + e.getMessage())), 500);
        }
    }

    /**
     * Extrahiert einen Parameter aus dem Query-String.
     *
     * @param query Der Query-String (z.B. "raumName=SushiMasters&spielerName=Michel")
     * @param param Der Name des Parameters
     * @return Der Wert des Parameters oder null
     */
    private String extractQueryParam(String query, String param) {
        if (query == null) {
            return null;
        }
        for (String part : query.split("&")) {
            String[] kv = part.split("=");
            if (kv.length == 2 && kv[0].equals(param)) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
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