package org.sushi.shared.messages;

import java.time.LocalDateTime;

public class Message {
    private final String sender;
    private final String text;
    private final String timestamp;

    public Message(String sender, String content,  LocalDateTime timestamp) {
        this.sender = sender;
        this.text = content;
        this.timestamp = timestamp.toString();
    }

    public String getSender() { return sender; }
    public String getText() { return text; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + sender + ": " + text;
    }
}
