package org.sushi.server.network.authentification;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.AuthController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * HTTP-Handler zur Verarbeitung von Account-Aktivierungsanfragen.
 * <p>
 * Der {@code ActivateAccountHandler} akzeptiert ausschliesslich POST-Anfragen.
 * Er liest den Request-Body aus, uebergibt ihn an den {@link AuthController}
 * zur Aktivierung eines Benutzerkontos und sendet die resultierende JSON-Antwort
 * an den Client zurueck.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Validierung der HTTP-Methode (nur POST erlaubt)</li>
 *     <li>Auslesen des Request-Bodys</li>
 *     <li>Weiterleitung des Aktivierungstokens an den AuthController</li>
 *     <li>Rueckgabe einer JSON-Antwort an den Client</li>
 * </ul>
 * </p>
 *
 * @author Michel Ange Nji-Le
 * @version 1.0
 * @see AuthController
 * @see com.sun.net.httpserver.HttpHandler
 */
public class ActivateAccountHandler implements HttpHandler {

    /**
     * Controller, der die Aktivierungslogik fuer Benutzerkonten bereitstellt.
     */
    private final AuthController authController;

    /**
     * Erstellt einen neuen ActivateAccountHandler.
     *
     * @param authController der Controller, der die Account-Aktivierung durchfuehrt
     */
    public ActivateAccountHandler(AuthController authController) {
        this.authController = authController;
    }

    /**
     * Verarbeitet eingehende HTTP-Anfragen zur Account-Aktivierung.
     * <p>
     * Nur POST-Anfragen sind erlaubt. Der Request-Body wird als UTF-8-String
     * eingelesen und an {@link AuthController#activateAccount(String)} uebergeben.
     * Die Antwort wird als JSON an den Client zurueckgesendet.
     * </p>
     *
     * @param exchange das HttpExchange-Objekt, das Request und Response kapselt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // Nur POST zulassen
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        // Request-Body lesen
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        // Aktivierung durchfuehren
        String response = authController.activateAccount(body);
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

        // Header setzen
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");

        // Antwort senden
        exchange.sendResponseHeaders(200, responseBytes.length);
        exchange.getResponseBody().write(responseBytes);
        exchange.close();
    }
}