package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.SpielController;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * HTTP-Handler fuer Spiel-bezogene Anfragen.
 * <p>
 * Diese Klasse verarbeitet:
 * <ul>
 *   <li>POST /spiel/waehleKarte - Kartenwahl eines Spielers</li>
 *   <li>GET /spiel/status - Abfrage des aktuellen Spielstatus</li>
 * </ul>
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Validierung der HTTP-Methode und des Pfads</li>
 *     <li>Auslesen des Request-Bodys fuer POST-Anfragen</li>
 *     <li>Auslesen der Query-Parameter fuer GET-Anfragen</li>
 *     <li>Weiterleitung der Anfragen an den SpielController</li>
 *     <li>Rueckgabe der JSON-Antwort an den Client</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielController
 * @see com.sun.net.httpserver.HttpHandler
 */
public class SpielHandler implements HttpHandler {

    private final SpielController controller;

    /**
     * Konstruktor fuer den SpielHandler.
     *
     * @param controller Der SpielController fuer die Verarbeitung
     */
    public SpielHandler(SpielController controller) {
        this.controller = controller;
    }

    /**
     * Verarbeitet eingehende HTTP-Anfragen.
     * <p>
     * Unterstuetzt werden:
     * <ul>
     *   <li>POST /spiel/waehleKarte - Kartenwahl</li>
     *   <li>GET /spiel/status - Spielstatus abrufen</li>
     * </ul>
     * </p>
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
     * <p>
     * Liest den Request-Body als UTF-8-String und leitet ihn an den
     * {@link SpielController#waehleKarte(String)} weiter.
     * </p>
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
     * <p>
     * Liest den Query-Parameter "raum" aus und leitet die Anfrage an den
     * {@link SpielController#getSpielStatus(String)} weiter.
     * </p>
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

            System.out.println("SpielHandler - Status Request fuer Raum: " + raumName);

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