package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.karten.*;
import org.sushi.shared.enums.StatusRaum;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ModelCompleteLastTest {

    @Test
    void testSpieler_AllDataBuilder() {
        Spieler s = Spieler.allDataBuilder()
            .id("id123")
            .benutzername("AllUser")
            .vorName("All")
            .nachName("User")
            .passwortHash("hash123456")
            .email("all@test.com")
            .status(org.sushi.shared.enums.SpielerStatus.ACTIVE)
            .anzahlGewonneneSpiel(5)
            .anzahlGespielteSpiele(10)
            .token("token123")
            .avatarPath("/avatar.png")
            .build();
        assertNotNull(s);
        assertEquals("AllUser", s.getBenutzername());
        assertEquals(5, s.getAnzahlGewonneneSpiel());
    }

    @Test
    void testSpieler_FromDto() {
        org.sushi.shared.dto.RegisterDTO dto = new org.sushi.shared.dto.RegisterDTO(
            "From", "Dto", "from@test.com", "FromUser", "password123", "/avatar.png"
        );
        Spieler s = Spieler.fromDto(dto);
        assertNotNull(s);
        assertEquals("FromUser", s.getBenutzername());
        assertEquals("/avatar.png", s.getAvatarPath());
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

    @Test
    void testSpieler_ToString() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        assertNotNull(s.toString());
    }

    @Test
    void testSpielraum_ToString() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        assertNotNull(raum.toString());
    }

    @Test
    void testHand_ConstructorEmpty() {
        Hand h = new Hand();
        assertNotNull(h);
        assertTrue(h.isEmpty());
    }

    @Test
    void testHand_AddNull_Throws() {
        Hand h = new Hand();
        assertThrows(IllegalArgumentException.class, () -> h.karteHinzufuegen(null));
    }

    @Test
    void testHand_RemoveNull_Throws() {
        Hand h = new Hand();
        assertThrows(IllegalArgumentException.class, () -> h.karteEntfernen((Karte) null));
    }

    @Test
    void testHand_ContainsKarte() {
        Hand h = new Hand();
        Karte k = new Maki(1);
        h.karteHinzufuegen(k);
        assertTrue(h.enthaeltKarte(k));
        assertTrue(h.enthaeltKarte("Maki (1 Rollen)"));
    }

    @Test
    void testRunde_GetSpieler() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        assertEquals(2, runde.getSpieler().size());
    }
}
