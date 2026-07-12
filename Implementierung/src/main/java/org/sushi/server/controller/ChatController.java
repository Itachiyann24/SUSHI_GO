package org.sushi.server.controller;

import org.sushi.server.service.ChatService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

import java.util.List;

/**
 * Controller fuer Chat-Nachrichten auf dem Sushi-Server.
 * <p>
 * Diese Klasse verarbeitet eingehende JSON-Anfragen fuer Chat-Nachrichten
 * vom Client. Sie delegiert die Geschaeftslogik an den {@link ChatService}
 * und gibt standardisierte JSON-Antworten zurueck.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Senden von Chat-Nachrichten</li>
 *     <li>Abrufen der letzten Nachricht pro Raum</li>
 *     <li>Abrufen aller Nachrichten pro Raum</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see ChatService
 * @see Message
 */
public class ChatController {

    private final ChatService chatService;

    /**
     * Konstruktor fuer den ChatController.
     *
     * @param chatService Der ChatService fuer die Geschaeftslogik
     */
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * Sendet eine Chat-Nachricht.
     * <p>
     * Erwartet einen JSON-String, der in ein {@link Message}-Objekt konvertiert wird.
     * Validiert die Nachricht und delegiert das Senden an den ChatService.
     * </p>
     *
     * @param requestBody JSON-String mit der Nachricht
     * @return JSON-Antwort: Erfolgsmeldung oder Fehlernachricht
     */
    public String sendMessage(String requestBody) {
        try {
            Message msg = Json.fromJson(requestBody, Message.class);
            if (msg == null || msg.getSender() == null || msg.getText() == null) {
                return Json.toJson(new ErrorResponse("Ungueltige Chat-Nachricht"));
            }
            chatService.sendMessage(msg);
            return Json.toJson(new SuccessResponse("Nachricht gesendet"));
        } catch (Exception e) {
            return Json.toJson(new ErrorResponse("Fehler beim Verarbeiten der Nachricht"));
        }
    }

    /**
     * Ruft die letzte Chat-Nachricht eines Raums ab.
     *
     * @param raumName Der Name des Raums
     * @return JSON-Antwort: Die letzte Nachricht oder eine Fehlermeldung,
     *         falls keine Nachrichten vorhanden sind
     */
    public String getLastMessage(String raumName) {
        Message last = chatService.getLastMessage(raumName);
        if (last == null) {
            return Json.toJson(new ErrorResponse("Keine Nachrichten vorhanden"));
        }
        return Json.toJson(last);
    }

    /**
     * Ruft alle Chat-Nachrichten eines Raums ab.
     *
     * @param raumName Der Name des Raums
     * @return JSON-Antwort: Liste aller Nachrichten als JSON-Array
     */
    public String getAllMessages(String raumName) {
        List<Message> all = chatService.getAllMessages(raumName);
        return Json.toJson(all);
    }
}