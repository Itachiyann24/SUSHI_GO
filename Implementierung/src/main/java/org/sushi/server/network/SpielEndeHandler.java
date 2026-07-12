package org.sushi.server.network;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.SpielController;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.util.Json;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Handler fuer die Anfrage zum Beenden eines Spiels.
 * <p>
 * Der {@code SpielEndeHandler} akzeptiert ausschliesslich POST-Anfragen.
 * Er leitet die Anfrage an den {@link SpielController} weiter, der das Spiel
 * beendet, den Gewinner ermittelt und die Punktestaende berechnet.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Validierung der HTTP-Methode (nur POST erlaubt)</li>
 *     <li>Auslesen des Request-Bodys</li>
 *     <li>Weiterleitung der Anfrage an den SpielController</li>
 *     <li>Rueckgabe einer JSON-Antwort mit Gewinner und Punktestaenden</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielController
 * @see com.sun.net.httpserver.HttpHandler
 */
public class SpielEndeHandler implements HttpHandler {

    private final SpielController spielController;

    /**
     * Konstruktor fuer den SpielEndeHandler.
     *
     * @param spielController Der SpielController fuer die Geschaeftslogik
     */
    public SpielEndeHandler(SpielController spielController) {
        this.spielController = spielController;
    }

    /**
     * Verarbeitet eingehende HTTP-Anfragen zum Beenden eines Spiels.
     * <p>
     * Nur POST-Anfragen sind erlaubt. Der Request-Body wird als UTF-8-String
     * eingelesen und an den {@link SpielController#beendeSpiel(String)}
     * uebergeben.
     * </p>
     * <p>
     * Moegliche Antworten:
     * <ul>
     *   <li>200 OK: Spiel erfolgreich beendet (mit Gewinner und Punktestaenden)</li>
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
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String response = spielController.beendeSpiel(body);

            exchange.getResponseHeaders().set("Content-Type", "application/json");
            byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();

        } catch (Exception e) {
            e.printStackTrace();
            String error = Json.toJson(new ErrorResponse("Serverfehler: " + e.getMessage()));
            exchange.sendResponseHeaders(500, error.getBytes().length);
            exchange.getResponseBody().write(error.getBytes());
            exchange.close();
        }
    }
}