package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.karten.*;
import org.sushi.shared.enums.StatusRaum;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ModelCompleteTest {

    // ============================================================
    // Spieler Tests
    // ============================================================
    @Test
    void testSpieler_Constructor() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        assertNotNull(s);
        assertEquals("TestUser", s.getBenutzername());
        assertEquals("Test", s.getVorName());
        assertEquals("User", s.getNachName());
        assertEquals("test@test.com", s.getEmail());
        assertNotNull(s.getId());
        assertNotNull(s.getToken());
    }

    @Test
    void testSpieler_Punkte() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.addPunkte(10);
        assertEquals(10, s.getPunkte());
        s.addPunkte(5);
        assertEquals(15, s.getPunkte());
        s.setPunkte(0);
        assertEquals(0, s.getPunkte());
    }

    @Test
    void testSpieler_Hand() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        assertNotNull(s.getHand());
        s.setHand(new Hand());
        assertNotNull(s.getHand());
    }

    @Test
    void testSpieler_Status() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.setStatusAsActive();
        assertEquals(org.sushi.shared.enums.SpielerStatus.ACTIVE, s.getStatus());
        s.setStatus(org.sushi.shared.enums.SpielerStatus.ONLINE);
        assertEquals(org.sushi.shared.enums.SpielerStatus.ONLINE, s.getStatus());
    }

    @Test
    void testSpieler_Avatar() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.setAvatarPath("/avatar.png");
        assertEquals("/avatar.png", s.getAvatarPath());
    }

    @Test
    void testSpieler_Bot() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        assertFalse(s.istBot());
        s.setIstBot(true);
        assertTrue(s.istBot());
    }

    @Test
    void testSpieler_Stats() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.erhoeheGewonneneSpiele();
        s.erhoeheGespielteSpiele();
        assertEquals(1, s.getAnzahlGewonneneSpiel());
        assertEquals(1, s.getAnzahlGespielteSpiele());
    }

    @Test
    void testSpieler_ToDto() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        var dto = s.toDto();
        assertEquals("TestUser", dto.benutzername());
    }

    // ============================================================
    // Spielraum Tests
    // ============================================================
    @Test
    void testSpielraum_Constructor() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        assertNotNull(raum);
        assertEquals("TestRaum", raum.getName());
        assertEquals(4, raum.getMaxSpieler());
        assertNotNull(raum.getRaumId());
    }

    @Test
    void testSpielraum_Status() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        raum.setStatus(StatusRaum.LAUFEND);
        assertEquals(StatusRaum.LAUFEND, raum.getStatus());
    }

    @Test
    void testSpielraum_SpielerListe() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        java.util.List<Spieler> list = new java.util.ArrayList<>();
        list.add(s);
        raum.setSpielerListe(list);
        assertEquals(1, raum.getSpielerListe().size());
    }

    @Test
    void testSpielraum_IstVoll() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 2, 30, "hostId");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        java.util.List<Spieler> list = new java.util.ArrayList<>();
        list.add(s1);
        list.add(s2);
        raum.setSpielerListe(list);
        assertTrue(raum.istVoll());
    }

    // ============================================================
    // Runde Tests
    // ============================================================
    @Test
    void testRunde_Constructor() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, java.util.Arrays.asList(s1, s2));
        assertNotNull(runde);
        assertEquals(1, runde.getRundenNummer());
        assertEquals(2, runde.getSpieler().size());
    }

    @Test
    void testRunde_KarteAusspielen() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, java.util.Arrays.asList(s1, s2));
        runde.karteAusspielen(s1, new Tempura());
        assertEquals(1, runde.getAusgespielteKarten(s1).size());
    }

    // ============================================================
    // Auslage Tests - CORRIGÉS
    // ============================================================
    @Test
    void testAuslage_Constructor() {
        Auslage auslage = new Auslage();
        assertNotNull(auslage);
    }

    @Test
    void testAuslage_AddKarte() {
        Auslage auslage = new Auslage(new ArrayList<>());
        auslage.addKarte(new Tempura());
        assertEquals(1, auslage.getAnzahlKarten());
    }

    @Test
    void testAuslage_RemoveKarte() {
        Auslage auslage = new Auslage(new ArrayList<>());
        Karte k = new Tempura();
        auslage.addKarte(k);
        assertTrue(auslage.removeKarte(k));
        assertEquals(0, auslage.getAnzahlKarten());
    }

    @Test
    void testAuslage_Clear() {
        Auslage auslage = new Auslage(new ArrayList<>());
        auslage.addKarte(new Tempura());
        auslage.clear();
        assertTrue(auslage.isEmpty());
    }
}
