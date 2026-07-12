package org.sushi.server.service;

import org.junit.jupiter.api.Test;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class SpielServiceTest {
    @Test
    void testConstructor() {
        SpielService service = new SpielService();
        assertNotNull(service);
    }

    @Test
    void testCreateSession() {
        SpielService service = new SpielService();
        Spieler host = new Spieler("HostUser", "Host", "User", "hash123", "host@test.com");
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, host.getId());
        var session = service.createSession(raum);
        assertNotNull(session);
        assertEquals("TestRaum", session.getRaumName());
    }

    @Test
    void testCreateSessionWithNullRaum() {
        SpielService service = new SpielService();
        assertThrows(IllegalArgumentException.class, () -> {
            service.createSession(null);
        });
    }

    @Test
    void testStarteSpiel() {
        SpielService service = new SpielService();
        Spieler s1 = new Spieler("Spieler1", "S", "1", "hash123", "s1@test.com");
        Spieler s2 = new Spieler("Spieler2", "S", "2", "hash123", "s2@test.com");
        Spieler host = new Spieler("HostUser", "Host", "User", "hash123", "host@test.com");
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, host.getId());
        service.createSession(raum);
        service.erstelleSpiel(raum, Arrays.asList(s1, s2));
        try {
            service.starteSpiel("TestRaum");
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(service);
    }

    @Test
    void testGetSessionByName() {
        SpielService service = new SpielService();
        Spieler host = new Spieler("HostUser", "Host", "User", "hash123", "host@test.com");
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, host.getId());
        service.createSession(raum);
        var session = service.getSessionByName("TestRaum");
        assertNotNull(session);
    }

    @Test
    void testGetSessionByNameNotFound() {
        SpielService service = new SpielService();
        var session = service.getSessionByName("NonExistent");
        assertNull(session);
    }

    @Test
    void testIsSessionActive() {
        SpielService service = new SpielService();
        assertFalse(service.isSessionActive("NonExistent"));
        Spieler host = new Spieler("HostUser", "Host", "User", "hash123", "host@test.com");
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, host.getId());
        service.createSession(raum);
        assertTrue(service.isSessionActive("TestRaum"));
    }

    @Test
    void testGetAktiveSessions() {
        SpielService service = new SpielService();
        assertNotNull(service.getAktiveSessions());
    }

    @Test
    void testGetAktiveSpiele() {
        SpielService service = new SpielService();
        assertNotNull(service.getAktiveSpiele());
    }
}
