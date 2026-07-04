package org.sushi.server.controller;

import org.sushi.server.service.ChatService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

import java.util.List;


public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    public String sendMessage(String requestBody) {
        try {
            Message msg = Json.fromJson(requestBody, Message.class);
            if (msg == null || msg.getSender() == null || msg.getText() == null) {
                return Json.toJson(new ErrorResponse("Ungültige Chat-Nachricht"));
            }
            chatService.sendMessage(msg);
            return Json.toJson(new SuccessResponse("Nachricht gesendet"));
        } catch (Exception e) {
            return Json.toJson(new ErrorResponse("Fehler beim Verarbeiten der Nachricht"));
        }
    }

    public String getLastMessage(String raumName) {
        Message last = chatService.getLastMessage(raumName);
        if (last == null) {
            return Json.toJson(new ErrorResponse("Keine Nachrichten vorhanden"));
        }
        return Json.toJson(last);
    }

    public String getAllMessages(String raumName) {
        List<Message> all = chatService.getAllMessages(raumName);
        return Json.toJson(all);
    }
}
