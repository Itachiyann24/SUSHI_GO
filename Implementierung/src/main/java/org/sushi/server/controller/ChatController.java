package org.sushi.server.controller;

import org.sushi.server.service.ChatService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;
/**
 * Controller zur Verarbeitung von Chat-bezogenen HTTP-Anfragen.
 * <p>
 * Der {@code ChatController} übernimmt das Empfangen, Validieren und Weiterleiten
 * von Chat-Nachrichten an den {@link ChatService}. Antworten werden als JSON-Strings
 * zurückgegeben und enthalten entweder Erfolgs- oder Fehlermeldungen.
 * </p>
 *
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Empfangen und Validieren eingehender Chat-Nachrichten</li>
 *     <li>Weiterleitung der Nachrichten an den ChatService</li>
 *     <li>Bereitstellung der zuletzt gesendeten Nachricht</li>
 *     <li>Standardisierte JSON-Fehlerbehandlung</li>
 * </ul>
 * @author Michel Ange Nji-Le
 */
public class ChatController {
    /**
     * Service, der die Geschäftslogik für das Senden und Abrufen von Chat-Nachrichten verwaltet.
     */
    private final ChatService chatService;
    /**
     * Erstellt einen neuen ChatController.
     *
     * @param chatService Service zur Verwaltung von Chat-Nachrichten
     */
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }
    /**
     * Verarbeitet eine eingehende Chat-Nachricht.
     * <p>
     * Erwartet einen JSON-String, der in ein {@link Message}-Objekt konvertiert wird.
     * Die Methode prüft, ob Sender und Text vorhanden sind. Bei ungültigen Eingaben
     * wird eine {@link ErrorResponse} zurückgegeben.
     * </p>
     *
     * @param requestBody JSON-String, der eine Chat-Nachricht repräsentiert
     * @return JSON-Antwort: Erfolgs- oder Fehlermeldung
     */
    public String sendMessage(String requestBody){
        try{
            Message msg = Json.fromJson(requestBody, Message.class);
            if(msg == null || msg.getSender() == null || msg.getText() == null){
                return Json.toJson(new ErrorResponse("Ungültige Chat-Nachricht"));
            }
            chatService.sendMessage(msg);
            return  Json.toJson(new SuccessResponse("Nachricht gesendet"));
        }catch(Exception e){
            return Json.toJson(new ErrorResponse("Fehler beim Verarbeiten der Nachricht"));
        }

    }
    /**
     * Gibt die zuletzt gesendete Chat-Nachricht zurück.
     * <p>
     * Falls keine Nachrichten vorhanden sind, wird eine {@link ErrorResponse}
     * zurückgegeben.
     * </p>
     *
     * @return JSON-Antwort: letzte Nachricht oder Fehlermeldung
     */
    public String getLastMessage() {
        Message last = chatService.getLastMessage();

        if (last == null) {
            return Json.toJson(new ErrorResponse("Keine Nachrichten vorhanden"));
        }

        return Json.toJson(last);
    }

    public String getAllMessages() {
    }
}
