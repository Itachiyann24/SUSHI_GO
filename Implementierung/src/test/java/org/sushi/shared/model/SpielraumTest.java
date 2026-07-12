package org.sushi.shared.model;

import org.junit.jupiter.api.Test;
import org.sushi.shared.enums.StatusRaum;
import static org.junit.jupiter.api.Assertions.*;

class SpielraumTest {
    @Test
    void testConstructor() {
        Spieler host = new Spieler("HostUser", "Host", "User", "hash123", "host@test.com");
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, host.getId());
        assertNotNull(raum);
        assertEquals("TestRaum", raum.getName());
        assertEquals(4, raum.getMaxSpieler());
    }

    @Test
    void testSetStatus() {
        Spieler host = new Spieler("HostUser", "Host", "User", "hash123", "host@test.com");
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, host.getId());
        raum.setStatus(StatusRaum.LAUFEND);
        assertEquals(StatusRaum.LAUFEND, raum.getStatus());
    }

    @Test
    void testGetRaumId() {
        Spieler host = new Spieler("HostUser", "Host", "User", "hash123", "host@test.com");
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, host.getId());
        assertNotNull(raum.getRaumId());
    }
}
