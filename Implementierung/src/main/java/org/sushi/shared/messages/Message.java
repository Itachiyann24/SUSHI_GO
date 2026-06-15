package org.sushi.shared.messages;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Message {
    private String sender;
    private String text;
    private String timestamp;
    private String roomId;

    // Pflicht für JSON-Deserialisierung
    public Message() {
    }

    public Message(String sender, String text, LocalDateTime timestamp, String roomId) {
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp.toString();
        this.roomId = roomId;
    }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    @Override
    public String toString() {
        String time = LocalDateTime.parse(timestamp).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        return "[" + time + "] \n" + sender + ": \n" + text;
    }
}


