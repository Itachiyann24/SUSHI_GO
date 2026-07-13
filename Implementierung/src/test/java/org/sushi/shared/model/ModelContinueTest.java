package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.karten.*;
import org.sushi.shared.enums.StatusRaum;
import org.sushi.shared.enums.SpielerStatus;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ModelContinueTest {

    // ============================================================
    // Spiel - Tests
    // ============================================================

    @Test
    void testSpiel_Constructor_2Spieler() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Spiel spiel = new Spiel(Arrays.asList(s1, s2));
        assertNotNull(spiel);
        assertEquals(2, spiel.getSpieler().size());
        assertEquals("WAITING", spiel.getStatus());
    }

    @Test
    void testSpiel_Constructor_5Spieler() {
        List<Spieler> spieler = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            spieler.add(new Spieler("Test" + i, "T", "" + i, "hash123456", "t" + i + "@test.com"));
        }
        Spiel spiel = new Spiel(spieler);
        assertNotNull(spiel);
        assertEquals(5, spiel.getSpieler().size());
    }

    @Test
    void testSpiel_Constructor_Invalid_Throws() {
        List<Spieler> unSeul = new ArrayList<>();
        unSeul.add(new Spieler("Test1", "T", "1", "hash123456", "t1@test.com"));
        assertThrows(IllegalArgumentException.class, () -> new Spiel(unSeul));
        
        List<Spieler> six = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            six.add(new Spieler("Test" + i, "T", "" + i, "hash123456", "t" + i + "@test.com"));
        }
        assertThrows(IllegalArgumentException.class, () -> new Spiel(six));
    }

    @Test
    void testSpiel_StarteSpiel() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Spiel spiel = new Spiel(Arrays.asList(s1, s2));
        spiel.starteSpiel();
        assertEquals(1, spiel.getAktuelleRunde());
        assertEquals(1, spiel.getAktuellerZug());
        assertEquals(10, spiel.getKartenProSpieler());
        assertEquals("WAITING", spiel.getStatus());
    }

    @Test
    void testSpiel_GetSetStatus() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Spiel spiel = new Spiel(Arrays.asList(s1, s2));
        spiel.setStatus("REVEAL");
        assertEquals("REVEAL", spiel.getStatus());
    }

    @Test
    void testSpiel_SetSession() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Spiel spiel = new Spiel(Arrays.asList(s1, s2));
        SpielSession session = new SpielSession("roomId", "roomName");
        spiel.setSession(session);
        assertNotNull(spiel.getSpieler());
    }

    // ============================================================
    // SpielSession - Tests
    // ============================================================

    @Test
    void testSpielSession_Constructor() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        assertNotNull(session);
        assertEquals("TestRoom", session.getRaumName());
        assertEquals("WAITING", session.getSpielStatus());
        assertEquals(30, session.getTimerSekunden());
        assertTrue(session.isAktiv());
    }

    @Test
    void testSpielSession_AddSpieler() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        session.addSpieler(s);
        assertEquals(1, session.getSpielerAnzahl());
        assertTrue(session.getSpieler().containsKey(s.getId()));
    }

    @Test
    void testSpielSession_RemoveSpieler() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        session.addSpieler(s);
        session.removeSpieler(s.getId());
        assertEquals(0, session.getSpielerAnzahl());
    }

    @Test
    void testSpielSession_GetSpielerInReihenfolge() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        session.addSpieler(s1);
        session.addSpieler(s2);
        List<Spieler> list = session.getSpielerInReihenfolge();
        assertEquals(2, list.size());
    }

    @Test
    void testSpielSession_GetSpielerIds() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        session.addSpieler(s);
        List<String> ids = session.getSpielerIds();
        assertTrue(ids.contains(s.getId()));
    }

    @Test
    void testSpielSession_KarteWaehlen() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        session.addSpieler(s);
        boolean result = session.karteWaehlen(s.getId(), "Maki", 1);
        assertTrue(result);
        assertTrue(session.spielerHatGewaehlt(s.getId(), 1));
    }

    @Test
    void testSpielSession_AlleSpielerHabenGewaehlt() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        session.addSpieler(s1);
        session.addSpieler(s2);
        session.karteWaehlen(s1.getId(), "Maki", 1);
        session.karteWaehlen(s2.getId(), "Tempura", 1);
        assertTrue(session.alleSpielerHabenGewaehlt(1));
    }

    @Test
    void testSpielSession_GetAnzahlGewaehlt() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        session.addSpieler(s1);
        session.addSpieler(s2);
        session.karteWaehlen(s1.getId(), "Maki", 1);
        assertEquals(1, session.getAnzahlGewaehlt(1));
    }

    @Test
    void testSpielSession_GetSpielerOhneWahl() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        session.addSpieler(s1);
        session.addSpieler(s2);
        session.karteWaehlen(s1.getId(), "Maki", 1);
        List<String> sansWahl = session.getSpielerOhneWahl(1);
        assertTrue(sansWahl.contains(s2.getId()));
        assertEquals(1, sansWahl.size());
    }

    @Test
    void testSpielSession_GetAktuelleKartenMitNamen() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        session.addSpieler(s1);
        session.karteWaehlen(s1.getId(), "Maki", 1);
        Map<String, String> karten = session.getAktuelleKartenMitNamen();
        assertTrue(karten.containsKey("Test1"));
        assertEquals("Maki", karten.get("Test1"));
    }

    @Test
    void testSpielSession_ResetTimer() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        session.setTimerSekunden(10);
        session.resetTimer();
        assertEquals(30, session.getTimerSekunden());
    }

    @Test
    void testSpielSession_DecrementTimer() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        session.decrementTimer();
        assertEquals(29, session.getTimerSekunden());
    }

    @Test
    void testSpielSession_SetAktiv() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        session.setAktiv(false);
        assertFalse(session.isAktiv());
    }

    @Test
    void testSpielSession_SetPunktestaende() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Map<String, Integer> points = new HashMap<>();
        points.put("Spieler1", 10);
        points.put("Spieler2", 15);
        session.setPunktestaende(points);
        assertEquals(10, session.getPunktestaende().get("Spieler1"));
        assertEquals(15, session.getPunktestaende().get("Spieler2"));
    }

    @Test
    void testSpielSession_AddPunktestand() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        session.addPunktestand("Spieler1", 10);
        assertEquals(10, session.getPunktestaende().get("Spieler1"));
    }

    @Test
    void testSpielSession_SetGewinner() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        session.setGewinner("Spieler1");
        assertEquals("Spieler1", session.getGewinner());
    }

    @Test
    void testSpielSession_ToString() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        assertNotNull(session.toString());
    }
}
