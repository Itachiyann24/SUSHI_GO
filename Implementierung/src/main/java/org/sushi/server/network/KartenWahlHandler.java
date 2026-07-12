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
 * <p>
 * Der {@code KartenWahlHandler} akzeptiert ausschliesslich POST-Anfragen.
 * Er liest den Request-Body aus, uebergibt ihn an den {@link SpielController},
 * der die Kartenwahl verarbeitet, und sendet die resultierende JSON-Antwort
 * an den Client zurueck.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Validierung der HTTP-Methode (nur POST erlaubt)</li>
 *     <li>Auslesen des Request-Bodys</li>
 *     <li>Validierung des JSON-Formats</li>
 *     <li>Weiterleitung der Kartenwahl an den SpielController</li>
 *     <li>Rueckgabe einer JSON-Antwort an den Client</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 3.0 - Mit erweiterten Debug-Logs
 * @see SpielController
 * @see com.sun.net.httpserver.HttpHandler
 */
public class KartenWahlHandler implements HttpHandler {

    private final SpielController spielController;

    /**
     * Konstruktor fuer den KartenWahlHandler.
     *
     * @param spielController Der SpielController fuer die Geschaeftslogik
     */
    public KartenWahlHandler(SpielController spielController) {
        this.spielController = spielController;
        System.out.println("KartenWahlHandler initialisiert");
    }

    /**
     * Verarbeitet eingehende HTTP-Anfragen zur Kartenwahl.
     * <p>
     * Nur POST-Anfragen sind erlaubt. Der Request-Body wird als UTF-8-String
     * eingelesen, auf Gueltigkeit geprueft und an den
     * {@link SpielController#waehleKarte(String)} uebergeben.
     * </p>
     * <p>
     * Moegliche Antworten:
     * <ul>
     *   <li>200 OK: Karte erfolgreich gewaehlt</li>
     *   <li>400 Bad Request: Ungueltige Anfrage oder JSON-Format</li>
     *   <li>405 Method Not Allowed: Nur POST erlaubt</li>
     *   <li>500 Internal Server Error: Interner Server-Fehler</li>
     * </ul>
     * </p>
     *
     * @param exchange das HttpExchange-Objekt, das Request und Response kapselt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        System.out.println("[KartenWahlHandler] handle() AUFGERUFEN!");
        System.out.println("[KartenWahlHandler] Methode: " + exchange.getRequestMethod());
        System.out.println("[KartenWahlHandler] Pfad: " + exchange.getRequestURI().getPath());
        System.out.println("[KartenWahlHandler] Remote: " + exchange.getRemoteAddress());

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            System.err.println("[SERVER] Method not allowed: " + exchange.getRequestMethod());
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            System.out.println("=== [SERVER] KARTENWAHL EMPFANGEN ===");
            System.out.println("[SERVER] Request Body: " + body);

            if (body == null || body.trim().isEmpty()) {
                System.err.println("[SERVER] Body ist leer!");
                sendResponse(exchange, Json.toJson(new ErrorResponse("Body ist leer")), 400);
                return;
            }

            if (!body.trim().startsWith("{") || !body.trim().endsWith("}")) {
                System.err.println("[SERVER] Body ist kein gueltiges JSON!");
                sendResponse(exchange, Json.toJson(new ErrorResponse("Ungueltiges JSON-Format")), 400);
                return;
            }

            if (spielController == null) {
                System.err.println("[SERVER] spielController IST NULL!");
                sendResponse(exchange, Json.toJson(new ErrorResponse("Interner Serverfehler")), 500);
                return;
            }

            System.out.println("[SERVER] Rufe spielController.waehleKarte() auf...");
            String response = spielController.waehleKarte(body);
            System.out.println("[SERVER] Controller Antwort: " + response);

            sendResponse(exchange, response, 200);

        } catch (Exception e) {
            System.err.println("[SERVER] Fehler in KartenWahlHandler: " + e.getMessage());
            e.printStackTrace();
            sendResponse(exchange, Json.toJson(new ErrorResponse("Interner Serverfehler: " + e.getMessage())), 500);
        }
    }

    /**
     * Sendet eine HTTP-Antwort an den Client.
     *
     * @param exchange Das HttpExchange-Objekt
     * @param response Der JSON-Antwort-String
     * @param statusCode Der HTTP-Statuscode
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    private void sendResponse(HttpExchange exchange, String response, int statusCode) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
        System.out.println("[SERVER] Antwort gesendet (Status: " + statusCode + ")");
    }
}