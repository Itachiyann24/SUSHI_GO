package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.Spielraum;
import org.sushi.shared.model.SpielSession;
import static org.junit.jupiter.api.Assertions.*;

class SpielServiceRealTest {

    private SpielService spielService;

    @BeforeEach
    void setUp() {
        spielService = new SpielService();
    }

    @Test
    void testCreateSession() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        SpielSession session = spielService.createSession(raum);
        assertNotNull(session);
        assertEquals("TestRaum", session.getRaumName());
    }

    @Test
    void testGetSessionByName() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        SpielSession session = spielService.getSessionByName("TestRaum");
        assertNotNull(session);
        assertEquals("TestRaum", session.getRaumName());
    }

    @Test
    void testGetSessionByName_NotFound() {
        SpielSession session = spielService.getSessionByName("Invalid");
        assertNull(session);
    }

    @Test
    void testIsSessionActive() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        assertTrue(spielService.isSessionActive("TestRaum"));
        assertFalse(spielService.isSessionActive("Invalid"));
    }

    @Test
    void testForceStopGame() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        boolean result = spielService.forceStopGame("TestRaum");
        assertTrue(result);
        assertFalse(spielService.isSessionActive("TestRaum"));
    }

    @Test
    void testForceStopGame_NotFound() {
        boolean result = spielService.forceStopGame("Invalid");
        assertFalse(result);
    }

    @Test
    void testGetAktiveSessions() {
        var sessions = spielService.getAktiveSessions();
        assertNotNull(sessions);
    }

    @Test
    void testGetAktiveSpiele() {
        var spiele = spielService.getAktiveSpiele();
        assertNotNull(spiele);
    }
}
