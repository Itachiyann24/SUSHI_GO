package org.sushi.client.service;

import org.sushi.client.event.ChatListener;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class ChatClientService {
    private final ClientVerbindung verbindung;
    private String lastTimestamp = null;
    private String lastText = null;
    private String lastSender = null;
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
    }

    public void fetchLastMessage() {
        String url = "/chat/last?raumName=" + URLEncoder.encode(raumName, StandardCharsets.UTF_8);
        String json = verbindung.get(url);

        Message msg = Json.fromJson(json, Message.class);

        if (msg == null || msg.getSender() == null || msg.getText() == null || msg.getTimestamp() == null) {
            return ;
        }

        if (msg.getSender().equals(lastSender) && msg.getText().equals(lastText)) {
            return;
        }

        if (msg.getTimestamp().equals(lastTimestamp)) {
            return ;
        }

        lastTimestamp = msg.getTimestamp();
        lastSender = msg.getSender();
        lastText = msg.getText();

        if (listener != null) {
            listener.onChatMessageReceived(msg);
        }
    }


}
