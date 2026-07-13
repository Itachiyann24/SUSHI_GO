package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.karten.*;
import org.sushi.shared.enums.StatusRaum;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ModelLastTest {

    @Test
    void testSpieler_GetSetHand() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        Hand h = new Hand();
        h.karteHinzufuegen(new Maki(1));
        s.setHand(h);
        assertEquals(1, s.getHand().getAnzahlKarten());
    }

    @Test
    void testSpieler_GetSetAuswahl() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        Karte k = new Tempura();
        s.setAuswahlTemporaire(k);
        assertNotNull(s.getAuswahlTemporaire());
    }

    @Test
    void testSpieler_AuslageAdd() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.getAuslage().add(new Tempura());
        assertEquals(1, s.getAuslage().size());
    }

    @Test
    void testSpielraum_Constructor() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        assertNotNull(raum);
        assertEquals("TestRaum", raum.getName());
    }

    @Test
    void testSpielraum_Status() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        raum.setStatus(StatusRaum.LAUFEND);
        assertEquals(StatusRaum.LAUFEND, raum.getStatus());
    }

    @Test
    void testSpielraum_SetSpiel() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Spiel spiel = new Spiel(Arrays.asList(s1, s2));
        raum.setSpiel(spiel);
        assertNotNull(raum.getSpiel());
    }

    @Test
    void testHand_ConstructorWithList() {
        List<Karte> karten = new ArrayList<>();
        karten.add(new Maki(1));
        Hand h = new Hand(karten);
        assertEquals(1, h.getAnzahlKarten());
    }

    @Test
    void testHand_GetKartenCopy() {
        Hand h = new Hand();
        h.karteHinzufuegen(new Maki(1));
        List<Karte> copy = h.getKarten();
        copy.clear();
        assertEquals(1, h.getAnzahlKarten());
    }

    @Test
    void testRunde_GetAlleAusgespielteKarten() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        runde.karteAusspielen(s1, new Tempura());
        var all = runde.getAlleAusgespielteKarten();
        assertEquals(1, all.get(s1).size());
    }

    @Test
    void testRunde_ToString() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        assertNotNull(runde.toString());
    }

    @Test
    void testAuslage_SetKarten() {
        Auslage auslage = new Auslage();
        List<Karte> karten = new ArrayList<>();
        karten.add(new Tempura());
        auslage.setKarten(karten);
        assertEquals(1, auslage.getAnzahlKarten());
    }

    @Test
    void testAuslage_ToString() {
        Auslage auslage = new Auslage(new ArrayList<>());
        assertNotNull(auslage.toString());
    }
}
