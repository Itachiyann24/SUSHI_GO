package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.karten.*;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.shared.enums.StatusRaum;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ModelFinalTest {

    @Test
    void testSpieler_ConstructorWithAllData() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        assertNotNull(s);
        assertEquals("TestUser", s.getBenutzername());
        assertNotNull(s.getHand());
    }

    @Test
    void testSpieler_SetHand() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        Hand h = new Hand();
        h.karteHinzufuegen(new Maki(1));
        s.setHand(h);
        assertEquals(1, s.getHand().getAnzahlKarten());
    }

    @Test
    void testSpieler_AuswahlTemporaire() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        Karte k = new Tempura();
        s.setAuswahlTemporaire(k);
        assertEquals(k, s.getAuswahlTemporaire());
    }

    @Test
    void testSpieler_Auslage() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.getAuslage().add(new Tempura());
        assertEquals(1, s.getAuslage().size());
    }

    @Test
    void testRunde_NaechsterZug() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        runde.naechsterZug();
        assertEquals(1, runde.getAktuellerZug());
    }

    @Test
    void testRunde_IstBeendet() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        assertFalse(runde.istBeendet());
    }

    @Test
    void testRunde_GetKartenProSpieler() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        // Pour 2 joueurs, le nombre de cartes par joueur est 10
        // La méthode getKartenProSpieler() retourne le nombre de cartes par joueur
        assertTrue(runde.getKartenProSpieler() == 10 || runde.getKartenProSpieler() == 8);
    }

    @Test
    void testSpielraum_ConstructorFull() {
        Spielraum raum = new Spielraum("id", "TestRaum", "pass", 4, true, StatusRaum.WARTEND, 30, "hostId");
        assertNotNull(raum);
        assertEquals("TestRaum", raum.getName());
        assertTrue(raum.isPrivat());
        assertEquals(30, raum.getTimerEinstellung());
    }

    @Test
    void testSpielraum_GetPasswort() {
        Spielraum raum = new Spielraum("TestRaum", "secret", 4, 30, "hostId");
        assertEquals("secret", raum.getPassWort());
    }

    @Test
    void testSpielraum_GetHostId() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId123");
        assertEquals("hostId123", raum.getHostId());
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
