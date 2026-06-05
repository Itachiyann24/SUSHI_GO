package org.sushi.server.network.chat;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.ChatController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
/**
 * HTTP-Handler zum Abrufen der zuletzt gesendeten Chat-Nachricht.
 * <p>
 * Der {@code ChatLastHandler} verarbeitet ausschließlich GET-Anfragen.
 * Er ruft den {@link ChatController} auf, um die letzte gespeicherte
 * Nachricht abzurufen, und sendet die Antwort als JSON an den Client zurück.
 * </p>
 *
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Validierung der HTTP-Methode (nur GET erlaubt)</li>
 *     <li>Abruf der letzten Chat-Nachricht über den Controller</li>
 *     <li>Rückgabe einer JSON-Antwort an den Client</li>
 * </ul>
 * @author Michel Ange Nji-Le
 */
public class ChatLastHandler implements HttpHandler {
    /**
     * Controller, der die Geschäftslogik für das Abrufen der letzten Nachricht bereitstellt.
     */
    private final ChatController controller;
    /**
     * Erstellt einen neuen ChatLastHandler.
     *
     * @param controller der Controller, der die letzte Chat-Nachricht liefert
     */
    public ChatLastHandler(ChatController controller) {
        this.controller = controller;
    }
    /**
     * Verarbeitet eingehende HTTP-Anfragen.
     * <p>
     * Nur GET-Anfragen sind erlaubt. Die Methode ruft den
     * {@link ChatController#getLastMessage()} auf und sendet die
     * JSON-Antwort an den Client zurück.
     * </p>
     *
     * @param exchange das HttpExchange-Objekt, das Request und Response kapselt
     * @throws IOException wenn beim Schreiben der Antwort ein Fehler auftritt
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Nur GET zulassen
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }
        // Nachricht abrufen
        String response = controller.getLastMessage();
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        // Header setzen
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, responseBytes.length);
        // Antwort senden
        exchange.getResponseBody().write(responseBytes);
        exchange.close();
    }
}
