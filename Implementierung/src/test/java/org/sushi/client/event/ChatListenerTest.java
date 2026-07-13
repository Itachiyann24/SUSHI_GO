package org.sushi.client.event;

import org.junit.jupiter.api.Test;
import org.sushi.client.event.ChatListener;
import org.sushi.shared.messages.Message;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ChatListenerTest {

    static class TestChatListener implements ChatListener {
        Message lastMessage;

        @Override
        public void onChatMessageReceived(Message msg) {
            this.lastMessage = msg;
        }
    }

    @Test
    void testOnChatMessageReceived() {
        // Arrange
        TestChatListener listener = new TestChatListener();
        LocalDateTime timestamp = LocalDateTime.parse("2026-07-13T17:29:00");
        Message msg = new Message("Michel", "Salut", timestamp, "Raum1");

        // Act
        listener.onChatMessageReceived(msg);

        // Assert
        assertNotNull(listener.lastMessage);
        assertEquals("Michel", listener.lastMessage.getSender());
        assertEquals("Salut", listener.lastMessage.getText());
    }
}