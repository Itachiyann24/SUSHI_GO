package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.service.LobbyService;
import org.sushi.server.service.SpielService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.util.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Handler fuer die Kartenwahl eines Spielers.
 * Verarbeitet POST-Anfragen an /spiel/waehleKarte
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class KartenWahlHandler implements HttpHandler {

    private final LobbyService lobbyService;

    public KartenWahlHandler(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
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
            System.out.println("KartenWahl Request: " + body);

            // DTO parsen
            KartenWahlDTO dto = Json.fromJson(body, KartenWahlDTO.class);

            // Validierung
            if (dto == null || dto.raumName() == null || dto.spielerName() == null || dto.kartenName() == null) {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Ungueltige Kartenwahl")), 400);
                return;
            }

            // SpielService ueber LobbyService holen
            SpielService spielService = lobbyService.getSpielService();

            // Kartenwahl verarbeiten
            boolean success = spielService.waehleKarte(
                    dto.raumName(),
                    dto.spielerName(),
                    dto.kartenName(),
                    dto.runde(),
                    dto.zug()
            );

            if (success) {
                // Pruefen ob alle gewaehlt haben
                boolean alleGewaehlt = spielService.alleSpielerHabenGewaehlt(dto.raumName());

                if (alleGewaehlt) {
                    // Karten fuer Enthuellung abrufen
                    Map<String, String> karten = spielService.getGewaehlteKarten(dto.raumName());

                    // SpielStatusDTO mit Enthuellungsdaten
                    SpielStatusDTO statusDTO = new SpielStatusDTO(
                            "REVEAL",
                            dto.runde(),
                            dto.zug(),
                            0,
                            karten,
                            null
                    );

                    sendResponse(exchange, Json.toJson(statusDTO), 200);
                } else {
                    // Normale Erfolgsantwort
                    sendResponse(exchange, Json.toJson(new SuccessResponse("Karte gewaehlt")), 200);
                }
            } else {
                sendResponse(exchange, Json.toJson(new ErrorResponse("Fehler bei der Kartenwahl")), 400);
            }

        } catch (Exception e) {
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