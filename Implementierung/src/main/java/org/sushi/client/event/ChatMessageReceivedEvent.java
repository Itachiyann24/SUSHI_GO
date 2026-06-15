package org.sushi.client.event;

import java.time.LocalDateTime;

public class ChatMessageReceivedEvent {
    private final String sender;
    private final String text;
    private final String timestamp;
    private final String roomId;

    public ChatMessageReceivedEvent(String sender, String text, String timestamp, String roomId) {
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp;
        this.roomId = roomId;
    }

    public String getSender() {
        return sender;
    }
    public String getText() {
        return text;
    }
    public String getTimestamp() {
        return timestamp;
    }
}
