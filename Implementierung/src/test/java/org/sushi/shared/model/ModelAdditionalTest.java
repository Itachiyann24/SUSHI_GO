package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.karten.*;
import org.sushi.shared.enums.SpielerStatus;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ModelAdditionalTest {

    // ============================================================
    // Spieler Additional Tests
    // ============================================================
    @Test
    void testSpieler_Builder() {
        Spieler s = Spieler.builder()
            .benutzername("BuilderUser")
            .vorName("Builder")
            .nachName("User")
            .passwortHash("hash123456")
            .email("builder@test.com")
            .avatarPath("/avatar.png")
            .build();
        assertNotNull(s);
        assertEquals("BuilderUser", s.getBenutzername());
        assertEquals("/avatar.png", s.getAvatarPath());
    }

    @Test
    void testSpieler_AllDataBuilder() {
        Spieler s = Spieler.allDataBuilder()
            .id("id123")
            .benutzername("AllUser")
            .vorName("All")
            .nachName("User")
            .passwortHash("hash123456")
            .email("all@test.com")
            .status(SpielerStatus.ACTIVE)
            .anzahlGewonneneSpiel(5)
            .anzahlGespielteSpiele(10)
            .token("token123")
            .avatarPath("/avatar.png")
            .build();
        assertNotNull(s);
        assertEquals("AllUser", s.getBenutzername());
        assertEquals(5, s.getAnzahlGewonneneSpiel());
        assertEquals(10, s.getAnzahlGespielteSpiele());
    }

    @Test
    void testSpieler_FromDto() {
        org.sushi.shared.dto.RegisterDTO dto = new org.sushi.shared.dto.RegisterDTO(
            "From", "Dto", "from@test.com", "FromUser", "password123", "/avatar.png"
        );
        Spieler s = Spieler.fromDto(dto);
        assertNotNull(s);
        assertEquals("FromUser", s.getBenutzername());
        assertEquals("From", s.getVorName());
        assertEquals("Dto", s.getNachName());
        assertEquals("from@test.com", s.getEmail());
    }

    @Test
    void testSpieler_ToBestSpieler() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.erhoeheGewonneneSpiele();
        var best = s.toBestSpieler();
        assertNotNull(best);
        assertEquals("TestUser", best.benutzerName());
        assertEquals(1, best.anzahlGewonneneSpiele());
    }

    // ============================================================
    // Hand Additional Tests
    // ============================================================
    @Test
    void testHand_ConstructorWithList() {
        List<Karte> karten = new ArrayList<>();
        karten.add(new Maki(1));
        karten.add(new Maki(2));
        Hand h = new Hand(karten);
        assertEquals(2, h.getAnzahlKarten());
    }

    @Test
    void testHand_GetKarten_ReturnsCopy() {
        Hand h = new Hand();
        h.karteHinzufuegen(new Maki(1));
        List<Karte> copy = h.getKarten();
        copy.clear();
        assertEquals(1, h.getAnzahlKarten());
    }

    // ============================================================
    // Runde Additional Tests
    // ============================================================
    @Test
    void testRunde_GetAlleAusgespielteKarten() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, java.util.Arrays.asList(s1, s2));
        runde.karteAusspielen(s1, new Tempura());
        var all = runde.getAlleAusgespielteKarten();
        assertEquals(1, all.get(s1).size());
    }

    @Test
    void testRunde_ToString() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, java.util.Arrays.asList(s1, s2));
        assertNotNull(runde.toString());
    }

    // ============================================================
    // Spielraum Additional Tests
    // ============================================================
    @Test
    void testSpielraum_EnthaeltSpieler() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        List<Spieler> list = new ArrayList<>();
        list.add(s);
        raum.setSpielerListe(list);
        assertTrue(raum.enthaeltSpieler(s.getId()));
        assertFalse(raum.enthaeltSpieler("inexistant"));
    }

    @Test
    void testSpielraum_ToString() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        assertNotNull(raum.toString());
    }
}
