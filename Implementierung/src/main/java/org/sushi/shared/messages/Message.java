package org.sushi.shared.messages;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Message {
    private UUID id;
    private String sender;
    private String text;
    private String timestamp;
    private String raumName;

    // Pflicht für JSON-Deserialisierung
    public Message() {
    }

    public Message(String sender, String text, LocalDateTime timestamp, String raumName) {
        this.id = UUID.randomUUID();
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp.toString();
        this.raumName = raumName;
    }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getRaumName() { return raumName; }
    public void setRaumName(String raumName) { this.raumName = raumName; }

    public UUID getId(){
        return id;
    }

    public void setId(UUID id){ this.id = id; }

    @Override
    public String toString() {
        String time = LocalDateTime.parse(timestamp).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        return "[" + time + "] \n" + sender + ": \n" + text;
    }
}


