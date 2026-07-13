package org.sushi.server.repository;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryAdditionalTest {

    @Test
    void testChatRepository_AddAndGet() {
        ChatRepository repo = new ChatRepository();
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        repo.addMessage(msg);
        var messages = repo.getAllMessages("room1");
        assertEquals(1, messages.size());
        assertEquals("Hello", messages.get(0).getText());
    }

    @Test
    void testChatRepository_GetLast() {
        ChatRepository repo = new ChatRepository();
        org.sushi.shared.messages.Message msg1 = new org.sushi.shared.messages.Message(
            "Sender1", "First", java.time.LocalDateTime.now(), "room1"
        );
        org.sushi.shared.messages.Message msg2 = new org.sushi.shared.messages.Message(
            "Sender2", "Last", java.time.LocalDateTime.now(), "room1"
        );
        repo.addMessage(msg1);
        repo.addMessage(msg2);
        var last = repo.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Last", last.getText());
    }

    @Test
    void testChatRepository_EmptyRoom() {
        ChatRepository repo = new ChatRepository();
        var messages = repo.getAllMessages("inexistant");
        assertNotNull(messages);
        assertTrue(messages.isEmpty());
    }

    @Test
    void testChatRepository_LastEmptyRoom() {
        ChatRepository repo = new ChatRepository();
        var last = repo.getLastMessage("inexistant");
        assertNull(last);
    }

    @Test
    void testChatRepository_MultipleRooms() {
        ChatRepository repo = new ChatRepository();
        org.sushi.shared.messages.Message msg1 = new org.sushi.shared.messages.Message(
            "Sender1", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        org.sushi.shared.messages.Message msg2 = new org.sushi.shared.messages.Message(
            "Sender2", "World", java.time.LocalDateTime.now(), "room2"
        );
        repo.addMessage(msg1);
        repo.addMessage(msg2);
        assertEquals(1, repo.getAllMessages("room1").size());
        assertEquals(1, repo.getAllMessages("room2").size());
    }
}
