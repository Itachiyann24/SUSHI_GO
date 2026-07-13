package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.*;
import org.sushi.shared.model.karten.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class SpielServiceCompleteTest {

    private SpielService spielService;

    @BeforeEach
    void setUp() {
        spielService = new SpielService();
    }

    @Test
    void testConstructor_InitializesCorrectly() {
        assertNotNull(spielService);
        assertNotNull(spielService.getAktiveSessions());
        assertNotNull(spielService.getAktiveSpiele());
    }

    @Test
    void testCreateSession_Valid_Success() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        SpielSession session = spielService.createSession(raum);
        assertNotNull(session);
        assertEquals("TestRaum", session.getRaumName());
        assertTrue(session.isAktiv());
        assertEquals("WAITING", session.getSpielStatus());
    }

    @Test
    void testCreateSession_NullRaum_Throws() {
        assertThrows(IllegalArgumentException.class, () -> spielService.createSession(null));
    }

    @Test
    void testGetSessionByName_Valid_ReturnsSession() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        SpielSession session = spielService.getSessionByName("TestRaum");
        assertNotNull(session);
        assertEquals("TestRaum", session.getRaumName());
    }

    @Test
    void testGetSessionByName_Invalid_ReturnsNull() {
        SpielSession session = spielService.getSessionByName("Invalid");
        assertNull(session);
    }

    @Test
    void testIsSessionActive_Valid_ReturnsTrue() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        assertTrue(spielService.isSessionActive("TestRaum"));
    }

    @Test
    void testIsSessionActive_Invalid_ReturnsFalse() {
        assertFalse(spielService.isSessionActive("Invalid"));
    }

    @Test
    void testForceStopGame_Valid_Success() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        boolean result = spielService.forceStopGame("TestRaum");
        assertTrue(result);
        assertFalse(spielService.isSessionActive("TestRaum"));
    }

    @Test
    void testForceStopGame_Invalid_ReturnsFalse() {
        boolean result = spielService.forceStopGame("Invalid");
        assertFalse(result);
    }

    @Test
    void testGetAktiveSessions_ReturnsList() {
        Spielraum raum1 = new Spielraum("Raum1", "pass", 4, 30, "hostId");
        Spielraum raum2 = new Spielraum("Raum2", "pass", 4, 30, "hostId");
        spielService.createSession(raum1);
        spielService.createSession(raum2);
        var sessions = spielService.getAktiveSessions();
        assertNotNull(sessions);
        assertTrue(sessions.size() >= 2);
    }

    @Test
    void testGetAktiveSpiele_ReturnsList() {
        var spiele = spielService.getAktiveSpiele();
        assertNotNull(spiele);
    }

    @Test
    void testErstelleSpiel_Valid_Success() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        List<Spieler> spieler = Arrays.asList(
            new Spieler("Test1", "T", "1", "hash123456", "t1@test.com"),
            new Spieler("Test2", "T", "2", "hash123456", "t2@test.com")
        );
        Spiel spiel = spielService.erstelleSpiel(raum, spieler);
        assertNotNull(spiel);
        assertEquals(2, spiel.getSpieler().size());
    }

    @Test
    void testErstelleSpiel_NullRaum_Throws() {
        List<Spieler> spieler = Arrays.asList(
            new Spieler("Test1", "T", "1", "hash123456", "t1@test.com"),
            new Spieler("Test2", "T", "2", "hash123456", "t2@test.com")
        );
        assertThrows(IllegalArgumentException.class, () -> spielService.erstelleSpiel(null, spieler));
    }

    @Test
    void testErstelleSpiel_TooFewPlayers_Throws() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        List<Spieler> spieler = Arrays.asList(
            new Spieler("Test1", "T", "1", "hash123456", "t1@test.com")
        );
        assertThrows(IllegalArgumentException.class, () -> spielService.erstelleSpiel(raum, spieler));
    }

    @Test
    void testErstelleSpiel_TooManyPlayers_Throws() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        List<Spieler> spieler = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            spieler.add(new Spieler("Test" + i, "T", "" + i, "hash123456", "t" + i + "@test.com"));
        }
        assertThrows(IllegalArgumentException.class, () -> spielService.erstelleSpiel(raum, spieler));
    }

    @Test
    void testStarteSpiel_Valid_Success() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        List<Spieler> spieler = Arrays.asList(
            new Spieler("Test1", "T", "1", "hash123456", "t1@test.com"),
            new Spieler("Test2", "T", "2", "hash123456", "t2@test.com")
        );
        spielService.erstelleSpiel(raum, spieler);
        boolean result = spielService.starteSpiel("TestRaum");
        assertTrue(result);
        SpielSession session = spielService.getSessionByName("TestRaum");
        assertNotNull(session);
        assertEquals("WAITING", session.getSpielStatus());
    }

    @Test
    void testStarteSpiel_InvalidRoom_ReturnsFalse() {
        boolean result = spielService.starteSpiel("Invalid");
        assertFalse(result);
    }

    @Test
    void testGetSpiel_Valid_ReturnsSpiel() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        List<Spieler> spieler = Arrays.asList(
            new Spieler("Test1", "T", "1", "hash123456", "t1@test.com"),
            new Spieler("Test2", "T", "2", "hash123456", "t2@test.com")
        );
        spielService.erstelleSpiel(raum, spieler);
        Spiel spiel = spielService.getSpiel("TestRaum");
        assertNotNull(spiel);
    }

    @Test
    void testGetSpiel_Invalid_ReturnsNull() {
        Spiel spiel = spielService.getSpiel("Invalid");
        assertNull(spiel);
    }

    @Test
    void testWaehleKarte_Valid_Success() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        
        List<Spieler> spieler = Arrays.asList(s1, s2);
        spielService.erstelleSpiel(raum, spieler);
        spielService.starteSpiel("TestRaum");
        
        // Ajouter des cartes à la main APRÈS avoir démarré le jeu
        s1.getHand().karteHinzufuegen(new DummyKarte("Maki", "maki"));
        s2.getHand().karteHinzufuegen(new DummyKarte("Tempura", "tempura"));
        
        boolean result = spielService.waehleKarte("TestRaum", "Test1", "Maki", 1, 1);
        assertTrue(result);
    }

    @Test
    void testWaehleKarte_InvalidRoom_ReturnsFalse() {
        boolean result = spielService.waehleKarte("Invalid", "Test1", "Maki", 1, 1);
        assertFalse(result);
    }

    @Test
    void testWaehleKarte_InvalidPlayer_ReturnsFalse() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        
        List<Spieler> spieler = Arrays.asList(s1, s2);
        spielService.erstelleSpiel(raum, spieler);
        spielService.starteSpiel("TestRaum");
        
        s1.getHand().karteHinzufuegen(new DummyKarte("Maki", "maki"));
        s2.getHand().karteHinzufuegen(new DummyKarte("Tempura", "tempura"));
        
        boolean result = spielService.waehleKarte("TestRaum", "InvalidPlayer", "Maki", 1, 1);
        assertFalse(result);
    }

    @Test
    void testBeendeSpiel_Valid_Success() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        
        List<Spieler> spieler = Arrays.asList(s1, s2);
        spielService.erstelleSpiel(raum, spieler);
        spielService.starteSpiel("TestRaum");
        
        String winner = spielService.beendeSpiel("TestRaum");
        assertNotNull(winner);
        assertFalse(spielService.isSessionActive("TestRaum"));
    }

    @Test
    void testBeendeSpiel_Invalid_ReturnsNull() {
        String winner = spielService.beendeSpiel("Invalid");
        assertNull(winner);
    }

    @Test
    void testGetPunktestaende_Valid_ReturnsMap() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        
        SpielSession session = spielService.createSession(raum);
        session.addSpieler(s1);
        session.addSpieler(s2);
        s1.addPunkte(10);
        s2.addPunkte(15);
        
        var points = spielService.getPunktestaende("TestRaum");
        assertNotNull(points);
        assertEquals(2, points.size());
        assertEquals(10, points.get("Test1").intValue());
        assertEquals(15, points.get("Test2").intValue());
    }

    @Test
    void testGetPunktestaende_Invalid_ReturnsEmptyMap() {
        var points = spielService.getPunktestaende("Invalid");
        assertNotNull(points);
        assertTrue(points.isEmpty());
    }

    @Test
    void testFuehreBotZuegeAus_Valid_Success() {
        Spielraum raum = new Spielraum("BotRaum", "pass", 4, 30, "hostId");
        Spieler bot = new Spieler("Bot_1", "Bot", "Einfach", "hash123456", "bot@test.com");
        bot.setIstBot(true);
        bot.getHand().karteHinzufuegen(new DummyKarte("Maki", "maki"));
        Spieler human = new Spieler("Human1", "H", "1", "hash123456", "h1@test.com");
        human.getHand().karteHinzufuegen(new DummyKarte("Tempura", "tempura"));
        
        List<Spieler> spieler = Arrays.asList(bot, human);
        spielService.erstelleSpiel(raum, spieler);
        spielService.starteSpiel("BotRaum");
        
        int result = spielService.fuehreBotZuegeAus("BotRaum");
        assertTrue(result >= 0);
    }

    @Test
    void testFuehreBotZuegeAus_Invalid_ReturnsZero() {
        int result = spielService.fuehreBotZuegeAus("Invalid");
        assertEquals(0, result);
    }

    @Test
    void testContinueSpiel_Valid_Success() {
        Spielraum raum = new Spielraum("ContinueRaum", "pass", 4, 30, "hostId");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        
        List<Spieler> spieler = Arrays.asList(s1, s2);
        spielService.erstelleSpiel(raum, spieler);
        spielService.starteSpiel("ContinueRaum");
        
        // Ajouter des cartes APRÈS le démarrage
        s1.getHand().karteHinzufuegen(new DummyKarte("Maki", "maki"));
        s2.getHand().karteHinzufuegen(new DummyKarte("Tempura", "tempura"));
        
        SpielSession session = spielService.getSessionByName("ContinueRaum");
        session.karteWaehlen(s1.getId(), "Maki", 1);
        session.karteWaehlen(s2.getId(), "Tempura", 1);
        
        boolean result = spielService.continueSpiel("ContinueRaum");
        assertTrue(result);
    }

    @Test
    void testContinueSpiel_Invalid_ReturnsFalse() {
        boolean result = spielService.continueSpiel("Invalid");
        assertFalse(result);
    }

    @Test
    void testWerteRundeAus_Valid_Success() {
        Spielraum raum = new Spielraum("WerteRaum", "pass", 4, 30, "hostId");
        Spieler s1 = new Spieler("Test1", "T", "1", "hash123456", "t1@test.com");
        Spieler s2 = new Spieler("Test2", "T", "2", "hash123456", "t2@test.com");
        
        List<Spieler> spieler = Arrays.asList(s1, s2);
        spielService.erstelleSpiel(raum, spieler);
        spielService.starteSpiel("WerteRaum");
        
        SpielSession session = spielService.getSessionByName("WerteRaum");
        session.karteWaehlen(s1.getId(), "Maki", 1);
        session.karteWaehlen(s2.getId(), "Tempura", 1);
        session.setGewaehlteKartenFuerEnthuellung(Map.of("Test1", "Maki", "Test2", "Tempura"));
        
        assertDoesNotThrow(() -> spielService.werteRundeAus("WerteRaum"));
    }

    @Test
    void testWerteRundeAus_Invalid_NoException() {
        assertDoesNotThrow(() -> spielService.werteRundeAus("Invalid"));
    }
}
