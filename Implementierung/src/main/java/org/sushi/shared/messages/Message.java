package org.sushi.shared.messages;

import java.time.LocalDateTime;

public class Message {
    private String sender;
    private String text;
    private String timestamp;
    private int roomId;

    public Message(String sender, String text, LocalDateTime timestamp, int roomId) {
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp.toString();
        this.roomId = roomId;
    }

    public String getSender() { return sender; }
    public String getText() { return text; }
    public String getTimestamp() { return timestamp; }
    public int getRoomId() { return roomId; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + sender + ": " + text;
    }
}

