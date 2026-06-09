package org.sushi.client.service;

import org.sushi.client.event.ChatMessageReceivedEvent;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

public class ChatClientService {
    private final ClientVerbindung verbindung;
    private final ClientEventBus eventBus;
    public ChatClientService(ClientVerbindung verbindung, ClientEventBus eventBus) {
        this.verbindung = verbindung;
        this.eventBus = eventBus;
    }

    public void sendMessage(Message message) {
        verbindung.post("/chat/send", Json.toJson(message));
    }

    public void fetchLastMessage(){
        Message msg = Json.fromJson(verbindung.get("/chat/last"), Message.class);
        if (msg == null || msg.getSender() == null || msg.getText() == null) {
            return;
        }

        eventBus.publish(new ChatMessageReceivedEvent(
                msg.getSender(),
                msg.getText(),
                msg.getTimestamp()
        ));
    }
}
