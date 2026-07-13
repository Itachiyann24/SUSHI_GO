package org.sushi.server.repository;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class RepositorySimpleTest {

    @Test
    void testChatRepository() {
        ChatRepository repo = new ChatRepository();
        assertNotNull(repo);
    }

    @Test
    void testSpielerRepository() {
        SpielerRepository repo = new SpielerRepository(null);
        assertNotNull(repo);
    }

    @Test
    void testSpielraumRepository() {
        SpielraumRepository repo = new SpielraumRepository(null);
        assertNotNull(repo);
    }

    @Test
    void testSpielerRaumRepository() {
        SpielerRaumRepository repo = new SpielerRaumRepository(null);
        assertNotNull(repo);
    }

    @Test
    void testChatRepository_AddMessage() {
        ChatRepository repo = new ChatRepository();
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        repo.addMessage(msg);
        assertEquals(1, repo.getAllMessages("room1").size());
    }

    @Test
    void testChatRepository_GetLastMessage() {
        ChatRepository repo = new ChatRepository();
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        repo.addMessage(msg);
        assertNotNull(repo.getLastMessage("room1"));
    }
}
