package org.sushi.shared.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class SpielTest {
    private Spieler spieler1;
    private Spieler spieler2;
    private Spiel spiel;

    @BeforeEach
    void setUp() {
        spieler1 = new Spieler("player1", "P", "1", "hash123", "p1@test.com");
        spieler2 = new Spieler("player2", "P", "2", "hash123", "p2@test.com");
        spiel = new Spiel(Arrays.asList(spieler1, spieler2));
    }

    @Test
    void testConstructor() {
        assertNotNull(spiel);
        assertEquals(2, spiel.getSpieler().size());
        assertEquals("WAITING", spiel.getStatus());
        assertEquals(1, spiel.getAktuelleRunde());
        assertEquals(1, spiel.getAktuellerZug());
    }

    @Test
    void testConstructorThrowsForLessThan2Players() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Spiel(Arrays.asList(spieler1));
        });
    }

    @Test
    void testConstructorThrowsForMoreThan5Players() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Spiel(Arrays.asList(
                spieler1, spieler2,
                new Spieler("p3", "P", "3", "hash123", "p3@test.com"),
                new Spieler("p4", "P", "4", "hash123", "p4@test.com"),
                new Spieler("p5", "P", "5", "hash123", "p5@test.com"),
                new Spieler("p6", "P", "6", "hash123", "p6@test.com")
            ));
        });
    }

    @Test
    void testStarteSpiel() {
        spiel.starteSpiel();
        assertEquals("WAITING", spiel.getStatus());
        assertTrue(spiel.getKartenProSpieler() > 0);
    }

    @Test
    void testStarteSpielWithDifferentPlayers() {
        // 3 joueurs
        Spieler s3 = new Spieler("player3", "P", "3", "hash123", "p3@test.com");
        Spiel spiel3 = new Spiel(Arrays.asList(spieler1, spieler2, s3));
        spiel3.starteSpiel();
        assertEquals(9, spiel3.getKartenProSpieler());
    }

    @Test
    void testGetKartenProSpieler() {
        spiel.starteSpiel();
        assertEquals(10, spiel.getKartenProSpieler());
    }

    @Test
    void testSetStatus() {
        spiel.setStatus("RUNNING");
        assertEquals("RUNNING", spiel.getStatus());
        spiel.setStatus("FINISHED");
        assertEquals("FINISHED", spiel.getStatus());
    }

    @Test
    void testSetSession() {
        SpielSession session = new SpielSession("session1", "test");
        spiel.setSession(session);
        assertNotNull(session);
    }

    @Test
    void testGetSpieler() {
        var spieler = spiel.getSpieler();
        assertEquals(2, spieler.size());
        assertEquals("player1", spieler.get(0).getBenutzername());
        assertEquals("player2", spieler.get(1).getBenutzername());
    }

    @Test
    void testGetAktuelleRunde() {
        assertEquals(1, spiel.getAktuelleRunde());
        spiel.setStatus("RUNNING");
        assertEquals(1, spiel.getAktuelleRunde());
    }

    @Test
    void testGetAktuellerZug() {
        assertEquals(1, spiel.getAktuellerZug());
    }

    @Test
    void testUpdateSessionStatus() {
        SpielSession session = new SpielSession("session1", "test");
        spiel.setSession(session);
        spiel.updateSessionStatus(session);
        assertEquals("WAITING", session.getSpielStatus());
        assertEquals(1, session.getAktuelleRunde());
        assertEquals(1, session.getAktuellerZug());
    }
}
