package org.sushi.shared.messages;

import java.time.LocalDateTime;

public class Message {
    private final String sender;
    private final String text;
    private final LocalDateTime timestamp;

    public Message(String sender, String content) {
        this.sender = sender;
        this.text = content;
        this.timestamp = LocalDateTime.now();
    }

    public String getSender() { return sender; }
    public String getText() { return text; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + sender + ": " + text;
    }
}
