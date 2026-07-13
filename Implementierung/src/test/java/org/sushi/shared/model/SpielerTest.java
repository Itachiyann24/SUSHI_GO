package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import org.sushi.shared.enums.SpielerStatus;
import static org.junit.jupiter.api.Assertions.*;

class SpielerTest {

    @Test
    void testConstructor() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        assertNotNull(s);
        assertEquals("TestUser", s.getBenutzername());
        assertNotNull(s.getId());
    }

    @Test
    void testAddPunkte() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.addPunkte(10);
        assertEquals(10, s.getPunkte());
        s.addPunkte(5);
        assertEquals(15, s.getPunkte());
    }

    @Test
    void testSetStatus() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.setStatus(SpielerStatus.ACTIVE);
        assertEquals(SpielerStatus.ACTIVE, s.getStatus());
    }

    @Test
    void testIstBot() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        assertFalse(s.istBot());
        s.setIstBot(true);
        assertTrue(s.istBot());
    }

    @Test
    void testToDto() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        var dto = s.toDto();
        assertEquals("TestUser", dto.benutzername());
    }
}
