package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.*;
import static org.junit.jupiter.api.Assertions.*;

class ServiceCompleteLastTest {

    @Test
    void testChatService_SendAndGet() {
        ChatRepository repo = new ChatRepository();
        ChatService s = new ChatService(repo);
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        s.sendMessage(msg);
        var last = s.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Hello", last.getText());
    }

    @Test
    void testChatService_GetAll() {
        ChatRepository repo = new ChatRepository();
        ChatService s = new ChatService(repo);
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        s.sendMessage(msg);
        var all = s.getAllMessages("room1");
        assertEquals(1, all.size());
    }

    @Test
    void testChatService_EmptyRoom() {
        ChatService s = new ChatService(new ChatRepository());
        var last = s.getLastMessage("inexistant");
        assertNull(last);
    }

    @Test
    void testChatService_GetAllEmpty() {
        ChatService s = new ChatService(new ChatRepository());
        var all = s.getAllMessages("inexistant");
        assertNotNull(all);
        assertTrue(all.isEmpty());
    }

    @Test
    void testChatService_MultipleMessages() {
        ChatRepository repo = new ChatRepository();
        ChatService s = new ChatService(repo);
        org.sushi.shared.messages.Message msg1 = new org.sushi.shared.messages.Message(
            "Sender1", "First", java.time.LocalDateTime.now(), "room1"
        );
        org.sushi.shared.messages.Message msg2 = new org.sushi.shared.messages.Message(
            "Sender2", "Second", java.time.LocalDateTime.now(), "room1"
        );
        s.sendMessage(msg1);
        s.sendMessage(msg2);
        var all = s.getAllMessages("room1");
        assertEquals(2, all.size());
    }

    @Test
    void testLobbyService_GetSpielService() {
        LobbyService s = new LobbyService(null, null, null);
        assertNotNull(s.getSpielService());
    }

    @Test
    void testSpielService_GetAktiveSessions() {
        SpielService s = new SpielService();
        var sessions = s.getAktiveSessions();
        assertNotNull(sessions);
    }

    @Test
    void testSpielService_GetAktiveSpiele() {
        SpielService s = new SpielService();
        var spiele = s.getAktiveSpiele();
        assertNotNull(spiele);
    }
}
