package org.sushi.shared.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpielSessionTest {
    @Test
    void testConstructor() {
        SpielSession session = new SpielSession("room1", "TestRoom");
        assertNotNull(session);
        assertEquals("room1", session.getRaumId());
        assertEquals("TestRoom", session.getRaumName());
        assertEquals("WAITING", session.getSpielStatus());
        assertTrue(session.isAktiv());
    }

    @Test
    void testAddSpieler() {
        SpielSession session = new SpielSession("room1", "TestRoom");
        Spieler spieler = new Spieler("Spieler1", "S", "1", "hash123", "s1@test.com");
        session.addSpieler(spieler);
        assertEquals(1, session.getSpielerAnzahl());
    }

    @Test
    void testSetSpielStatus() {
        SpielSession session = new SpielSession("room1", "TestRoom");
        session.setSpielStatus("REVEAL");
        assertEquals("REVEAL", session.getSpielStatus());
        assertEquals(0, session.getTimerSekunden());
    }

    @Test
    void testTimer() {
        SpielSession session = new SpielSession("room1", "TestRoom");
        session.resetTimer();
        assertEquals(30, session.getTimerSekunden());
        session.decrementTimer();
        assertEquals(29, session.getTimerSekunden());
    }
}
