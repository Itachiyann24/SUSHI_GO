package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.service.RaumService;
import org.sushi.shared.dto.ErstelleRaumDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.util.Json;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Handler für HTTP-Anfragen bezüglich Spielräumen.
 *
 * Diese Klasse verarbeitet:
 * - POST /rooms/create - Erstellen eines neuen Spielraums
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class RoomHandler implements HttpHandler {

    /** Service für die Raum-Logik */
    private final RaumService raumService;

    /**
     * Konstruktor für den RoomHandler.
     *
     * @param raumService Der RaumService für die Geschäftslogik
     */
    public RoomHandler(RaumService raumService) {
        this.raumService = raumService;
    }

    /**
     * Verarbeitet eingehende HTTP-Anfragen.
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // POST /rooms/create - Raum erstellen
        if ("POST".equals(method) && "/rooms/create".equals(path)) {
            handleCreateRoom(exchange);
        } else {
            // Unbekannte Anfrage
            exchange.sendResponseHeaders(404, -1);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Erstellen eines neuen Spielraums.
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    private void handleCreateRoom(HttpExchange exchange) throws IOException {
        try {
            // 1. Request Body lesen
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("RoomHandler - Request Body: " + body);

            // 2. JSON in DTO konvertieren
            ErstelleRaumDTO dto = Json.fromJson(body, ErstelleRaumDTO.class);

            // 3. Raum erstellen (Service aufrufen)
            SpielRaumDTO neuerRaum = raumService.createRoom(dto);

            // 4. Response als JSON vorbereiten
            String response = Json.toJson(neuerRaum);

            // 5. Response senden
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.getBytes().length);

            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();

            System.out.println("RoomHandler - Raum erstellt: " + neuerRaum.name());

        } catch (IllegalArgumentException e) {
            // Fehler: Ungültige Anfrage (z.B. Raumname bereits vergeben)
            String error = String.format("{\"error\":\"%s\"}", e.getMessage());
            exchange.sendResponseHeaders(400, error.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(error.getBytes());
            os.close();
            System.err.println("RoomHandler - Fehler: " + e.getMessage());

        } catch (Exception e) {
            // Interner Serverfehler
            e.printStackTrace();
            exchange.sendResponseHeaders(500, -1);
        }
    }
}