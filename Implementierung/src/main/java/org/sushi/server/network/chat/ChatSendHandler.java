package org.sushi.server.network.chat;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.sushi.server.controller.ChatController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
/**
 * HTTP-Handler zum Empfangen und Verarbeiten von Chat-Nachrichten über eine POST-Anfrage.
 * <p>
 * Der {@code ChatSendHandler} nimmt eingehende HTTP-Requests entgegen,
 * liest den Request-Body aus, validiert die HTTP-Methode und leitet die
 * Nachricht an den {@link ChatController} weiter. Die Antwort wird als
 * JSON-String an den Client zurückgesendet.
 * </p>
 *
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Entgegennahme von POST-Anfragen für Chat-Nachrichten</li>
 *     <li>Auslesen des Request-Bodys</li>
 *     <li>Weiterleitung an den ChatController</li>
 *     <li>Rückgabe einer JSON-Antwort an den Client</li>
 * </ul>
 * @author Michel Ange Nji-Le
 */
public class ChatSendHandler implements HttpHandler {
    /**
     * Controller, der die Geschäftslogik für das Senden von Chat-Nachrichten verarbeitet.
     */
    private final ChatController controller;
    /**
     * Erstellt einen neuen ChatSendHandler.
     *
     * @param controller der Controller, der die Chat-Nachrichten verarbeitet
     */
    public ChatSendHandler(ChatController controller) {
        this.controller = controller;
    }
    /**
     * Verarbeitet eingehende HTTP-Anfragen.
     * <p>
     * Nur POST-Anfragen sind erlaubt. Der Request-Body wird als UTF-8-String
     * eingelesen und an den {@link ChatController#sendMessage(String)} übergeben.
     * Die Antwort des Controllers wird als JSON zurückgesendet.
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
        // Nachricht verarbeiten
        String response = controller.sendMessage(body); //Controller wandelt json in message-objekt um
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        // Header setzen
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, responseBytes.length);
        // Antwort senden
        exchange.getResponseBody().write(responseBytes);
        exchange.close();
    }
}
