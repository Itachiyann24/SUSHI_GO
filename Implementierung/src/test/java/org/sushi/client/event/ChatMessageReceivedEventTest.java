package org.sushi.client.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChatMessageReceivedEventTest {

    @Test
    void testConstructorAndGetters() {
        ChatMessageReceivedEvent event =
                new ChatMessageReceivedEvent("Michel", "Salut", "2026-07-13T17:30:00", "Raum1");

        assertEquals("Michel", event.getSender());
        assertEquals("Salut", event.getText());
        assertEquals("2026-07-13T17:30:00", event.getTimestamp());
        assertEquals("Raum1", event.getRoomId());
    }
}
