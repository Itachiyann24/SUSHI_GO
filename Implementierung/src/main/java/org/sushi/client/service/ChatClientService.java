package org.sushi.client.service;

import org.sushi.client.event.ChatListener;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class ChatClientService {
    private final ClientVerbindung verbindung;
    private UUID lastId;
    private final String raumName;
    private ChatListener listener;

    public void setListener(ChatListener listener) {
        this.listener = listener;
    }


    public ChatClientService(ClientVerbindung verbindung,  String raumName) {
        this.verbindung = verbindung;
        this.raumName = raumName;
    }

    public void sendMessage(Message message) {
        verbindung.post("/chat/send", Json.toJson(message));
        this.lastId = message.getId();
    }

    public void fetchLastMessage() {
        String url = "/chat/last?raumName=" + URLEncoder.encode(raumName, StandardCharsets.UTF_8);
        String json = verbindung.get(url);

        Message msg = Json.fromJson(json, Message.class);

        if (msg == null || msg.getSender() == null || msg.getText() == null || msg.getTimestamp() == null) {
            return ;
        }

        if(msg.getId().equals(lastId)) {return;}

        if (listener != null) {
            listener.onChatMessageReceived(msg);
        }

        lastId = msg.getId();
    }


}
