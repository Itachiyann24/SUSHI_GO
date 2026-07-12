package org.sushi.server.network.authentification;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.AuthController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * HTTP-Handler zur Verarbeitung von Registrierungsanfragen.
 * <p>
 * Der {@code RegisterHandler} akzeptiert ausschliesslich POST-Anfragen.
 * Er liest den Request-Body aus, uebergibt ihn an den {@link AuthController},
 * der die Registrierung durchfuehrt, und sendet die resultierende JSON-Antwort
 * an den Client zurueck.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Validierung der HTTP-Methode (nur POST erlaubt)</li>
 *     <li>Auslesen des Request-Bodys</li>
 *     <li>Weiterleitung der Registrierungsdaten an den AuthController</li>
 *     <li>Rueckgabe einer JSON-Antwort an den Client</li>
 * </ul>
 * </p>
 *
 * @author Michel Ange Nji-Le
 * @version 1.0
 * @see AuthController
 * @see com.sun.net.httpserver.HttpHandler
 */
public class RegisterHandler implements HttpHandler {

    /**
     * Controller, der die Registrierungslogik bereitstellt.
     */
    private final AuthController authController;

    /**
     * Erstellt einen neuen RegisterHandler.
     *
     * @param authController der Controller, der den Registrierungsprozess durchfuehrt
     */
    public RegisterHandler(AuthController authController) {
        this.authController = authController;
    }

    /**
     * Verarbeitet eingehende HTTP-Registrierungsanfragen.
     * <p>
     * Nur POST-Anfragen sind erlaubt. Der Request-Body wird als UTF-8-String
     * eingelesen und an {@link AuthController#register(String)} uebergeben.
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

        // Registrierung durchfuehren
        String response = authController.register(body);
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

        // Header setzen
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");

        // Antwort senden
        exchange.sendResponseHeaders(200, responseBytes.length);
        exchange.getResponseBody().write(responseBytes);
        exchange.close();
    }
}