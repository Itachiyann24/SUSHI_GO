package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.*;
import org.sushi.shared.model.*;
import org.sushi.shared.model.karten.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ServiceContinueTest {

    // ============================================================
    // ChatService - Tests supplémentaires
    // ============================================================

    @Test
    void testChatService_SendAndGet() {
        ChatRepository repo = new ChatRepository();
        ChatService service = new ChatService(repo);
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        service.sendMessage(msg);
        var last = service.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Hello", last.getText());
        assertEquals("Sender", last.getSender());
    }

    @Test
    void testChatService_SendMultipleMessages() {
        ChatRepository repo = new ChatRepository();
        ChatService service = new ChatService(repo);
        org.sushi.shared.messages.Message msg1 = new org.sushi.shared.messages.Message(
            "Sender1", "First", java.time.LocalDateTime.now(), "room1"
        );
        org.sushi.shared.messages.Message msg2 = new org.sushi.shared.messages.Message(
            "Sender2", "Second", java.time.LocalDateTime.now(), "room1"
        );
        service.sendMessage(msg1);
        service.sendMessage(msg2);
        var all = service.getAllMessages("room1");
        assertEquals(2, all.size());
        assertEquals("First", all.get(0).getText());
        assertEquals("Second", all.get(1).getText());
    }

    @Test
    void testChatService_DifferentRooms() {
        ChatRepository repo = new ChatRepository();
        ChatService service = new ChatService(repo);
        org.sushi.shared.messages.Message msg1 = new org.sushi.shared.messages.Message(
            "Sender1", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        org.sushi.shared.messages.Message msg2 = new org.sushi.shared.messages.Message(
            "Sender2", "World", java.time.LocalDateTime.now(), "room2"
        );
        service.sendMessage(msg1);
        service.sendMessage(msg2);
        assertEquals(1, service.getAllMessages("room1").size());
        assertEquals(1, service.getAllMessages("room2").size());
    }

    @Test
    void testChatService_EmptyRoom() {
        ChatService service = new ChatService(new ChatRepository());
        var last = service.getLastMessage("inexistant");
        assertNull(last);
        var all = service.getAllMessages("inexistant");
        assertNotNull(all);
        assertTrue(all.isEmpty());
    }

    // ============================================================
    // LobbyService - Tests supplémentaires
    // ============================================================

    @Test
    void testLobbyService_Constructor() {
        LobbyService service = new LobbyService(null, null, null);
        assertNotNull(service);
        assertNotNull(service.getSpielService());
    }

    @Test
    void testLobbyService_GetSpielService() {
        LobbyService service = new LobbyService(null, null, null);
        SpielService spielService = service.getSpielService();
        assertNotNull(spielService);
    }

    // ============================================================
    // SpielService - Tests supplémentaires
    // ============================================================

    @Test
    void testSpielService_Constructor() {
        SpielService service = new SpielService();
        assertNotNull(service);
        assertNotNull(service.getAktiveSessions());
        assertNotNull(service.getAktiveSpiele());
    }

    @Test
    void testSpielService_GetAktiveSessions() {
        SpielService service = new SpielService();
        var sessions = service.getAktiveSessions();
        assertNotNull(sessions);
        assertTrue(sessions.isEmpty());
    }

    @Test
    void testSpielService_GetAktiveSpiele() {
        SpielService service = new SpielService();
        var spiele = service.getAktiveSpiele();
        assertNotNull(spiele);
        assertTrue(spiele.isEmpty());
    }

    @Test
    void testSpielService_CreateSession() {
        SpielService service = new SpielService();
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        SpielSession session = service.createSession(raum);
        assertNotNull(session);
        assertEquals("TestRaum", session.getRaumName());
    }

    @Test
    void testSpielService_GetSessionByName() {
        SpielService service = new SpielService();
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        service.createSession(raum);
        SpielSession session = service.getSessionByName("TestRaum");
        assertNotNull(session);
        assertEquals("TestRaum", session.getRaumName());
    }

    @Test
    void testSpielService_GetSessionByName_NotFound() {
        SpielService service = new SpielService();
        SpielSession session = service.getSessionByName("Inexistant");
        assertNull(session);
    }

    @Test
    void testSpielService_IsSessionActive() {
        SpielService service = new SpielService();
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        service.createSession(raum);
        assertTrue(service.isSessionActive("TestRaum"));
        assertFalse(service.isSessionActive("Inexistant"));
    }

    @Test
    void testSpielService_ForceStopGame() {
        SpielService service = new SpielService();
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        service.createSession(raum);
        boolean result = service.forceStopGame("TestRaum");
        assertTrue(result);
        assertFalse(service.isSessionActive("TestRaum"));
    }

    @Test
    void testSpielService_ForceStopGame_NotFound() {
        SpielService service = new SpielService();
        boolean result = service.forceStopGame("Inexistant");
        assertFalse(result);
    }
}
