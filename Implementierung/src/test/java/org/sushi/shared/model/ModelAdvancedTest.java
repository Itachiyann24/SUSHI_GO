package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.karten.*;
import org.sushi.shared.enums.StatusRaum;
import org.sushi.shared.enums.SpielerStatus;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ModelAdvancedTest {

    // ============================================================
    // Spieler - Tests supplémentaires
    // ============================================================

    @Test
    void testSpieler_Constructor_InvalidUsername_Throws() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Spieler("AB", "Test", "User", "hash123456", "test@test.com");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            new Spieler("ThisUsernameIsWayTooLongAndShouldFail", "Test", "User", "hash123456", "test@test.com");
        });
    }

    @Test
    void testSpieler_Constructor_InvalidPassword_Throws() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Spieler("TestUser", "Test", "User", "hash", "test@test.com");
        });
    }

    @Test
    void testSpieler_AllDataBuilder_WithAllFields() {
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
        assertEquals("id123", s.getId());
        assertEquals("token123", s.getToken());
        assertEquals(5, s.getAnzahlGewonneneSpiel());
        assertEquals(10, s.getAnzahlGespielteSpiele());
    }

    @Test
    void testSpieler_SetTokenAsNull() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        assertNotNull(s.getToken());
        s.setTokenAsNull();
        assertNull(s.getToken());
    }

    @Test
    void testSpieler_GetSetStatus() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.setStatus(SpielerStatus.ONLINE);
        assertEquals(SpielerStatus.ONLINE, s.getStatus());
        s.setStatus(SpielerStatus.IM_SPIEL);
        assertEquals(SpielerStatus.IM_SPIEL, s.getStatus());
        s.setStatus(SpielerStatus.OFFLINE);
        assertEquals(SpielerStatus.OFFLINE, s.getStatus());
    }

    @Test
    void testSpieler_GetSetAvatarPath() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        assertNull(s.getAvatarPath());
        s.setAvatarPath("/images/avatar.png");
        assertEquals("/images/avatar.png", s.getAvatarPath());
    }

    @Test
    void testSpieler_IstKomplexerBot() {
        Spieler s = new Spieler("Bot_1", "Bot", "Komplex", "hash123456", "bot@test.com");
        s.setIstBot(true);
        assertTrue(s.istBot());
        assertTrue(s.istKomplexerBot());
        
        Spieler s2 = new Spieler("Bot_2", "Bot", "Einfach", "hash123456", "bot2@test.com");
        s2.setIstBot(true);
        assertTrue(s2.istBot());
        assertFalse(s2.istKomplexerBot());
    }

    @Test
    void testSpieler_GetSetHand_Null() {
        Spieler s = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        s.setHand(null);
        assertNotNull(s.getHand());
        assertTrue(s.getHand().isEmpty());
    }

    // ============================================================
    // Spielraum - Tests supplémentaires
    // ============================================================

    @Test
    void testSpielraum_Constructor_Simple() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        assertNotNull(raum);
        assertNotNull(raum.getRaumId());
        assertEquals(StatusRaum.WARTEND, raum.getStatus());
        assertFalse(raum.istVoll());
    }

    @Test
    void testSpielraum_Constructor_WithStatus() {
        Spielraum raum = new Spielraum("id", "TestRaum", "pass", 4, true, StatusRaum.LAUFEND, 30, "hostId");
        assertEquals(StatusRaum.LAUFEND, raum.getStatus());
        assertEquals(4, raum.getMaxSpieler());
        assertEquals("pass", raum.getPassWort());
    }

    @Test
    void testSpielraum_IstVoll_WithList() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 2, 30, "hostId");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        List<Spieler> list = Arrays.asList(s1, s2);
        raum.setSpielerListe(list);
        assertTrue(raum.istVoll());
    }

    @Test
    void testSpielraum_EnthaeltSpieler_WithList() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        List<Spieler> list = Arrays.asList(s1, s2);
        raum.setSpielerListe(list);
        assertTrue(raum.enthaeltSpieler(s1.getId()));
        assertFalse(raum.enthaeltSpieler("inexistant"));
    }

    @Test
    void testSpielraum_GetSpiel() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        assertNull(raum.getSpiel());
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Spiel spiel = new Spiel(Arrays.asList(s1, s2));
        raum.setSpiel(spiel);
        assertNotNull(raum.getSpiel());
    }

    // ============================================================
    // Runde - Tests supplémentaires
    // ============================================================

    @Test
    void testRunde_Constructor_3Spieler() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Spieler s3 = new Spieler("Test3", "T", "3", "hash123456", "t3@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2, s3));
        assertEquals(3, runde.getSpieler().size());
        assertEquals(9, runde.getKartenProSpieler());
    }

    @Test
    void testRunde_Constructor_5Spieler() {
        List<Spieler> spieler = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            spieler.add(new Spieler("Test" + i, "T", "" + i, "hash123456", "t" + i + "@test.com"));
        }
        Runde runde = new Runde(1, spieler);
        assertEquals(5, runde.getSpieler().size());
        assertEquals(7, runde.getKartenProSpieler());
    }

    @Test
    void testRunde_AlleSpielerHabenGewaehlt_Empty() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        assertFalse(runde.alleSpielerHabenGewaehlt());
    }

    @Test
    void testRunde_AlleSpielerHabenGewaehlt_WithCards() {
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        runde.karteAusspielen(s1, new Tempura());
        runde.karteAusspielen(s2, new Sashimi());
        assertTrue(runde.alleSpielerHabenGewaehlt());
    }

    // ============================================================
    // Auslage - Tests supplémentaires
    // ============================================================

    @Test
    void testAuslage_Constructor_WithList() {
        List<Karte> karten = new ArrayList<>();
        karten.add(new Tempura());
        karten.add(new Sashimi());
        Auslage auslage = new Auslage(karten);
        assertEquals(2, auslage.getAnzahlKarten());
        assertFalse(auslage.isEmpty());
    }

    @Test
    void testAuslage_GetSetKarten() {
        Auslage auslage = new Auslage();
        assertNull(auslage.getKarten());
        List<Karte> karten = new ArrayList<>();
        karten.add(new Tempura());
        auslage.setKarten(karten);
        assertNotNull(auslage.getKarten());
        assertEquals(1, auslage.getAnzahlKarten());
    }

    @Test
    void testAuslage_AddKarte_Null() {
        Auslage auslage = new Auslage(new ArrayList<>());
        assertDoesNotThrow(() -> auslage.addKarte(null));
    }

    @Test
    void testAuslage_RemoveKarte_NotFound() {
        Auslage auslage = new Auslage(new ArrayList<>());
        Karte k = new Tempura();
        assertFalse(auslage.removeKarte(k));
    }

    // ============================================================
    // Hand - Tests supplémentaires
    // ============================================================

    @Test
    void testHand_RemoveByName_NotFound() {
        Hand h = new Hand();
        h.karteHinzufuegen(new Maki(1));
        Karte removed = h.karteEntfernen("Inexistant");
        assertNull(removed);
        assertEquals(1, h.getAnzahlKarten());
    }

    @Test
    void testHand_RemoveByName_Null() {
        Hand h = new Hand();
        h.karteHinzufuegen(new Maki(1));
        Karte removed = h.karteEntfernen((String) null);
        assertNull(removed);
        assertEquals(1, h.getAnzahlKarten());
    }

    @Test
    void testHand_RemoveByName_Empty() {
        Hand h = new Hand();
        h.karteHinzufuegen(new Maki(1));
        Karte removed = h.karteEntfernen("");
        assertNull(removed);
        assertEquals(1, h.getAnzahlKarten());
    }

    @Test
    void testHand_ContainsKarte_Null() {
        Hand h = new Hand();
        h.karteHinzufuegen(new Maki(1));
        assertFalse(h.enthaeltKarte((Karte) null));
        assertFalse(h.enthaeltKarte((String) null));
        assertFalse(h.enthaeltKarte(""));
    }

    @Test
    void testHand_ToString() {
        Hand h = new Hand();
        h.karteHinzufuegen(new Maki(1));
        assertNotNull(h.toString());
    }
}
