package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.BestSpieler;
import org.sushi.util.Json;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Handler für HTTP-Anfragen bezüglich der Bestenliste (Top 10 Spieler).
 *
 * Diese Klasse verarbeitet:
 * - GET /bestspieler - Auflisten der Top 10 Spieler nach Siegen
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class BestSpielerHandler implements HttpHandler {

    /** Service für die Lobby-Logik (zentral) */
    private final LobbyService lobbyService;

    /**
     * Konstruktor für den BestSpielerHandler.
     *
     * @param lobbyService Der LobbyService für die Geschäftslogik
     */
    public BestSpielerHandler(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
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

        // GET /bestspieler - Bestenliste abrufen
        if ("GET".equals(method) && "/bestspieler".equals(path)) {
            handleGetBestSpieler(exchange);
        } else {
            // Unbekannte Anfrage -> 404 Not Found
            exchange.sendResponseHeaders(404, -1);
        }
    }

    /**
     * Verarbeitet die Anfrage zum Abrufen der Bestenliste.
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    private void handleGetBestSpieler(HttpExchange exchange) throws IOException {
        try {
            // 1. Top 10 Spieler vom LobbyService abrufen
            List<BestSpieler> top10 = lobbyService.getBestenliste();

            // 2. Liste in JSON konvertieren
            String response = Json.toJson(top10);

            // 3. Response senden (200 OK)
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.getBytes().length);

            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();

            System.out.println("BestSpielerHandler - Top 10 Spieler gesendet: " + top10.size());

        } catch (Exception e) {
            // Interner Serverfehler (500 Internal Server Error)
            e.printStackTrace();
            exchange.sendResponseHeaders(500, -1);
        }
    }
}