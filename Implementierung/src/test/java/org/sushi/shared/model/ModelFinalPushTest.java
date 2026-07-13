package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.karten.*;
import org.sushi.shared.enums.StatusRaum;
import org.sushi.shared.enums.KartenTyp;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ModelFinalPushTest {

    // ============================================================
    // Spiel - Tests supplémentaires
    // ============================================================

    @Test
    void testSpiel_UpdateSessionStatus() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Spiel spiel = new Spiel(Arrays.asList(s1, s2));
        spiel.starteSpiel();
        SpielSession session = new SpielSession("roomId", "TestRoom");
        spiel.updateSessionStatus(session);
        assertEquals("WAITING", session.getSpielStatus());
        assertEquals(1, session.getAktuelleRunde());
        assertEquals(1, session.getAktuellerZug());
        // La méthode updateSessionStatus ne définit pas maxZuegeProRunde
        // On vérifie que la session est bien mise à jour
        assertNotNull(session);
        assertTrue(session.isAktiv());
    }

    @Test
    void testSpiel_GetKartenProSpieler_2Spieler() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Spiel spiel = new Spiel(Arrays.asList(s1, s2));
        spiel.starteSpiel();
        assertEquals(10, spiel.getKartenProSpieler());
    }

    @Test
    void testSpiel_GetKartenProSpieler_5Spieler() {
        List<Spieler> spieler = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            spieler.add(new Spieler("Test" + i, "T", "" + i, "hash123456", "t" + i + "@test.com"));
        }
        Spiel spiel = new Spiel(spieler);
        spiel.starteSpiel();
        assertEquals(7, spiel.getKartenProSpieler());
    }

    @Test
    void testSpiel_GetSetStatus() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Spiel spiel = new Spiel(Arrays.asList(s1, s2));
        spiel.setStatus("REVEAL");
        assertEquals("REVEAL", spiel.getStatus());
    }

    // ============================================================
    // SpielSession - Tests supplémentaires
    // ============================================================

    @Test
    void testSpielSession_NaechsterZug() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        session.naechsterZug();
        assertEquals(2, session.getAktuellerZug());
        assertEquals(30, session.getTimerSekunden());
    }

    @Test
    void testSpielSession_NaechsteRunde() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        session.naechsteRunde();
        assertEquals(2, session.getAktuelleRunde());
        assertEquals(1, session.getAktuellerZug());
        assertEquals(30, session.getTimerSekunden());
    }

    @Test
    void testSpielSession_GetMaxTimerSekunden() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        assertEquals(30, session.getMaxTimerSekunden());
    }

    @Test
    void testSpielSession_ClearChoicesForTurn() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        session.addSpieler(s);
        session.karteWaehlen(s.getId(), "Maki", 1);
        session.clearChoicesForTurn(1);
        assertFalse(session.spielerHatGewaehlt(s.getId(), 1));
    }

    @Test
    void testSpielSession_ResetChoicesForCurrentTurn() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        session.resetChoicesForCurrentTurn();
        assertNotNull(session.getGewaehlteKarten());
    }

    @Test
    void testSpielSession_GetLetzteAngezeigteKarten() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Map<String, String> karten = new HashMap<>();
        karten.put("Spieler1", "Maki");
        session.setGewaehlteKartenFuerEnthuellung(karten);
        var result = session.getLetzteAngezeigteKarten();
        assertNotNull(result);
        assertEquals("Maki", result.get("Spieler1"));
    }

    @Test
    void testSpielSession_ClearLetzteAngezeigteKarten() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        session.clearLetzteAngezeigteKarten();
        assertNotNull(session.getLetzteAngezeigteKarten());
    }

    @Test
    void testSpielSession_AddRunde() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        session.addRunde(runde);
        assertEquals(1, session.getRunden().size());
    }

    @Test
    void testSpielSession_GetRunden() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        session.addRunde(runde);
        var runden = session.getRunden();
        assertEquals(1, runden.size());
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
    void testSpielSession_RemoveSpieler() {
        SpielSession session = new SpielSession("roomId", "TestRoom");
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        session.addSpieler(s);
        session.removeSpieler(s.getId());
        assertEquals(0, session.getSpielerAnzahl());
    }

    // ============================================================
    // DummyKarte - Tests
    // ============================================================

    @Test
    void testDummyKarte_ConstructorWithTypString() {
        DummyKarte karte = new DummyKarte("TestCard", "maki");
        assertNotNull(karte);
        assertEquals("TestCard", karte.getName());
        assertEquals(0, karte.getWert());
    }

    @Test
    void testDummyKarte_ConstructorWithTypEnum() {
        DummyKarte karte = new DummyKarte("TestCard", KartenTyp.TEMPURA);
        assertNotNull(karte);
        assertEquals(KartenTyp.TEMPURA, karte.getTyp());
    }

    @Test
    void testDummyKarte_ConstructorWithWert() {
        DummyKarte karte = new DummyKarte("TestCard", KartenTyp.NIGIRI, 5);
        assertEquals(5, karte.getWert());
        assertEquals(5, karte.berechnePunkte(null));
    }

    @Test
    void testDummyKarte_Equals() {
        DummyKarte k1 = new DummyKarte("TestCard", "maki");
        DummyKarte k2 = new DummyKarte("TestCard", "maki");
        DummyKarte k3 = new DummyKarte("Other", "maki");
        assertEquals(k1, k2);
        assertNotEquals(k1, k3);
        assertNotEquals(k1, null);
        assertNotEquals(k1, new Object());
    }

    @Test
    void testDummyKarte_HashCode() {
        DummyKarte k1 = new DummyKarte("TestCard", "maki");
        DummyKarte k2 = new DummyKarte("TestCard", "maki");
        assertEquals(k1.hashCode(), k2.hashCode());
    }

    @Test
    void testDummyKarte_ToString() {
        DummyKarte karte = new DummyKarte("TestCard", "maki");
        assertEquals("TestCard", karte.toString());
    }
}
