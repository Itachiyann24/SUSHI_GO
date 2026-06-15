package org.sushi.client.service;

import org.sushi.client.event.ChatMessageReceivedEvent;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ChatClientService {
    private final ClientVerbindung verbindung;
    private final ClientEventBus eventBus;
    private String lastSender = null;
    private String lastText = null;
    private String roomId;

    public ChatClientService(ClientVerbindung verbindung, ClientEventBus eventBus, String roomId) {
        this.verbindung = verbindung;
        this.eventBus = eventBus;
        this.roomId = roomId;
    }

    public void sendMessage(Message message) {
        verbindung.post("/chat/send", Json.toJson(message));
        this.lastSender = message.getSender();
    }

    public void fetchLastMessage() {
        String url = "/chat/last?roomId=" + URLEncoder.encode(roomId, StandardCharsets.UTF_8);
        String json = verbindung.get(url);

        Message msg = Json.fromJson(json, Message.class);

        if (msg == null || msg.getSender() == null || msg.getText() == null) {
            return;
        }
        if (msg.getSender().equals(lastSender) ) {
            return;
        }

        lastSender = msg.getSender();

        eventBus.publish(new ChatMessageReceivedEvent(
                msg.getSender(),
                msg.getText(),
                msg.getTimestamp(),
                msg.getRoomId()
        ));
    }

}
