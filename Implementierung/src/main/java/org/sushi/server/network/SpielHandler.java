package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.SpielController;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * HTTP-Handler für Spiel-bezogene Anfragen.
 *
 * Verarbeitet:
 * - POST /spiel/waehleKarte - Kartenwahl eines Spielers
 * - GET /spiel/status - Abfrage des aktuellen Spielstatus
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class SpielHandler implements HttpHandler {

    private final SpielController controller;

    /**
     * Konstruktor für den SpielHandler.
     *
     * @param controller Der SpielController für die Verarbeitung
     */
    public SpielHandler(SpielController controller) {
        this.controller = controller;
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

        System.out.println("SpielHandler - Methode: " + method + ", Pfad: " + path);

        // POST /spiel/waehleKarte - Kartenwahl
        if ("POST".equals(method) && path.contains("/spiel/waehleKarte")) {
            handleWaehleKarte(exchange);
        }
        // GET /spiel/status - Spielstatus abrufen
        else if ("GET".equals(method) && path.contains("/spiel/status")) {
            handleGetStatus(exchange);
        }
        else {
            // Unbekannte Anfrage -> 404 Not Found
            exchange.sendResponseHeaders(404, -1);
        }
    }

    /**
     * Verarbeitet die Kartenwahl eines Spielers (POST /spiel/waehleKarte).
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    private void handleWaehleKarte(HttpExchange exchange) throws IOException {
        try {
            // Request-Body lesen
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("SpielHandler - Kartenwahl Request: " + body);

            // Anfrage an Controller weiterleiten
            String response = controller.waehleKarte(body);

            // Antwort senden
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();

        } catch (Exception e) {
            e.printStackTrace();
            exchange.sendResponseHeaders(500, -1);
        }
    }

    /**
     * Verarbeitet die Abfrage des Spielstatus (GET /spiel/status).
     *
     * @param exchange Die HTTP-Anfrage vom Client
     * @throws IOException Bei Fehlern beim Lesen/Schreiben
     */
    private void handleGetStatus(HttpExchange exchange) throws IOException {
        try {
            // Query-Parameter auslesen (z.B. ?raum=TestRaum)
            String query = exchange.getRequestURI().getQuery();
            String raumName = null;

            if (query != null && query.contains("raum=")) {
                raumName = query.split("=")[1];
                // Eventuelle URL-Kodierung entfernen
                if (raumName.contains("%20")) {
                    raumName = raumName.replace("%20", " ");
                }
            }

            System.out.println("SpielHandler - Status Request für Raum: " + raumName);

            // Anfrage an Controller weiterleiten
            String response = controller.getSpielStatus(raumName);

            // Antwort senden
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();

        } catch (Exception e) {
            e.printStackTrace();
            exchange.sendResponseHeaders(500, -1);
        }
    }
}