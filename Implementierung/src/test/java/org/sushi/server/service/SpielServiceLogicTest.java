package org.sushi.server.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.model.Hand;
import org.sushi.shared.model.Spiel;
import org.sushi.shared.model.SpielSession;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;
import org.sushi.shared.model.karten.Sashimi;
import org.sushi.shared.model.karten.Tempura;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SpielServiceLogicTest {

    private SpielService spielService;

    @BeforeEach
    void setUp() {
        spielService = new SpielService();
    }

    @AfterEach
    void tearDown() throws Exception {
        // Timer-Threads des Service beenden, damit keine Threads leaken
        java.lang.reflect.Field execField = SpielService.class.getDeclaredField("timerExecutor");
        execField.setAccessible(true);
        Object exec = execField.get(spielService);
        if (exec instanceof java.util.concurrent.ExecutorService es) {
            es.shutdownNow();
        }

        java.lang.reflect.Field tasksField = SpielService.class.getDeclaredField("timerTasks");
        tasksField.setAccessible(true);
        Object tasks = tasksField.get(spielService);
        if (tasks instanceof Map<?, ?> map) {
            for (Object v : map.values()) {
                if (v instanceof java.util.concurrent.ExecutorService es) {
                    es.shutdownNow();
                }
            }
        }
    }

    private Spieler player(String name, boolean bot) {
        Spieler s = new Spieler(name, "Vor", "Nach", "geheim123", name + "@mail.com");
        s.setIstBot(bot);
        return s;
    }

    private SpielSession session(String raum, List<Spieler> players) {
        Spielraum r = new Spielraum(raum, null, 5, 30, players.isEmpty() ? "host" : players.get(0).getId());
        SpielSession session = spielService.createSession(r);
        for (Spieler p : players) {
            session.addSpieler(p);
        }
        return session;
    }

    private Spielraum raum(String name) {
        return new Spielraum(name, null, 5, 30, "host");
    }

    // ============================================================
    // createSession / Session-Verwaltung
    // ============================================================

    @Test
    void testCreateSession_Null_WirftException() {
        assertThrows(IllegalArgumentException.class, () -> spielService.createSession(null));
    }

    @Test
    void testCreateSession_UndAbfragen() {
        SpielSession s = spielService.createSession(raum("R1"));
        assertNotNull(s);
        assertSame(s, spielService.getSessionByName("R1"));
        assertTrue(spielService.isSessionActive("R1"));
        assertFalse(spielService.isSessionActive("Unbekannt"));
        assertEquals(1, spielService.getAktiveSessions().size());
    }

    @Test
    void testBeendeSession_VorhandenUndFehlend() {
        spielService.createSession(raum("R1"));
        spielService.beendeSession("R1");
        assertFalse(spielService.isSessionActive("R1"));
        assertNull(spielService.getSessionByName("R1"));
        assertDoesNotThrow(() -> spielService.beendeSession("Ghost")); // kein NPE
    }

    @Test
    void testForceStopGame_VorhandenUndFehlend() {
        spielService.createSession(raum("R1"));
        assertTrue(spielService.forceStopGame("R1"));
        assertFalse(spielService.forceStopGame("Ghost"));
    }

    // ============================================================
    // erstelleSpiel / starteSpiel / getSpiel
    // ============================================================

    @Test
    void testErstelleSpiel_Null_WirftException() {
        assertThrows(IllegalArgumentException.class,
                () -> spielService.erstelleSpiel(null, List.of(player("Ann", false), player("Bob", false))));
    }

    @Test
    void testErstelleSpiel_FalscheSpielerzahl_WirftException() {
        assertThrows(IllegalArgumentException.class,
                () -> spielService.erstelleSpiel(raum("R1"), List.of(player("Ann", false))));
        List<Spieler> zuViele = new ArrayList<>();
        for (int i = 0; i < 6; i++) zuViele.add(player("PP" + i, false));
        assertThrows(IllegalArgumentException.class, () -> spielService.erstelleSpiel(raum("R1"), zuViele));
        assertThrows(IllegalArgumentException.class, () -> spielService.erstelleSpiel(raum("R1"), null));
    }

    @Test
    void testErstelleSpiel_Gueltig() {
        Spiel spiel = spielService.erstelleSpiel(raum("R1"), List.of(player("Ann", false), player("Bob", false)));
        assertNotNull(spiel);
        assertSame(spiel, spielService.getSpiel("R1"));
        assertEquals(1, spielService.getAktiveSpiele().size());
    }

    @Test
    void testStarteSpiel_OhneSpiel_False() {
        assertFalse(spielService.starteSpiel("Ghost"));
    }

    @Test
    void testStarteSpiel_Gueltig() {
        spielService.erstelleSpiel(raum("R1"), List.of(player("Ann", false), player("Bob", false)));
        boolean ok = spielService.starteSpiel("R1");
        assertTrue(ok);
        SpielSession s = spielService.getSessionByName("R1");
        assertEquals("WAITING", s.getSpielStatus());
        spielService.forceStopGame("R1"); // Timer stoppen
    }

    @Test
    void testGetSpiel_Fehlend_Null() {
        assertNull(spielService.getSpiel("Ghost"));
    }

    // ============================================================
    // waehleKarte
    // ============================================================

    @Test
    void testWaehleKarte_SpielBeendet_False() {
        session("R1", List.of(player("Ann", false)));
        spielService.forceStopGame("R1");
        assertFalse(spielService.waehleKarte("R1", "Ann", "Tempura", 1, 1));
    }

    @Test
    void testWaehleKarte_SessionNull_False() {
        assertFalse(spielService.waehleKarte("Ghost", "Ann", "Tempura", 1, 1));
    }

    @Test
    void testWaehleKarte_GameEnd_False() {
        SpielSession s = session("R1", List.of(player("Ann", false)));
        s.setSpielStatus("GAME_END");
        assertFalse(spielService.waehleKarte("R1", "Ann", "Tempura", 1, 1));
    }

    @Test
    void testWaehleKarte_SpielerNichtInSession_False() {
        session("R1", List.of(player("Ann", false)));
        assertFalse(spielService.waehleKarte("R1", "Unbekannt", "Tempura", 1, 1));
    }

    @Test
    void testWaehleKarte_BereitsGewaehlt_True() {
        Spieler a = player("Ann", false);
        SpielSession s = session("R1", List.of(a));
        s.karteWaehlen(a.getId(), "Tempura", 1);
        assertTrue(spielService.waehleKarte("R1", "Ann", "Tempura", 1, 1));
    }

    @Test
    void testWaehleKarte_KarteNichtInHand_False() {
        Spieler a = player("Ann", false);
        a.setHand(new Hand(new ArrayList<>(List.of(new Tempura()))));
        session("R1", List.of(a));
        assertFalse(spielService.waehleKarte("R1", "Ann", "GibtsNicht", 1, 1));
    }

    @Test
    void testWaehleKarte_Gueltig_NichtAlle_FuehrtBotZuegeAus() {
        Spieler a = player("Ann", false);
        Spieler b = player("Bob", false);
        a.setHand(new Hand(new ArrayList<>(List.of(new Tempura()))));
        b.setHand(new Hand(new ArrayList<>(List.of(new Sashimi()))));
        session("R1", List.of(a, b));
        assertTrue(spielService.waehleKarte("R1", "Ann", "Tempura", 1, 1));
    }

    @Test
    void testWaehleKarte_Gueltig_AlleGewaehlt_Reveal() {
        Spieler a = player("Ann", false);
        a.setHand(new Hand(new ArrayList<>(List.of(new Tempura()))));
        SpielSession s = session("R1", List.of(a));
        assertTrue(spielService.waehleKarte("R1", "Ann", "Tempura", 1, 1));
        assertEquals("REVEAL", s.getSpielStatus());
        spielService.forceStopGame("R1");
    }

    // ============================================================
    // fuehreBotZuegeAus
    // ============================================================

    @Test
    void testBotZuege_SpielBeendet() {
        session("R1", List.of(player("Ann", true)));
        spielService.forceStopGame("R1");
        assertEquals(0, spielService.fuehreBotZuegeAus("R1"));
    }

    @Test
    void testBotZuege_SessionNull() {
        assertEquals(0, spielService.fuehreBotZuegeAus("Ghost"));
    }

    @Test
    void testBotZuege_GameEnd() {
        SpielSession s = session("R1", List.of(player("Ann", true)));
        s.setSpielStatus("GAME_END");
        assertEquals(0, spielService.fuehreBotZuegeAus("R1"));
    }

    @Test
    void testBotZuege_AlleGewaehlt() {
        Spieler a = player("Ann", true);
        SpielSession s = session("R1", List.of(a));
        s.karteWaehlen(a.getId(), "Tempura", s.getAktuellerZug());
        assertEquals(0, spielService.fuehreBotZuegeAus("R1"));
    }

    @Test
    void testBotZuege_NichtBot_WirdUebersprungen() {
        Spieler a = player("Ann", false);
        a.setHand(new Hand(new ArrayList<>(List.of(new Tempura()))));
        session("R1", List.of(a));
        assertEquals(0, spielService.fuehreBotZuegeAus("R1"));
    }

    @Test
    void testBotZuege_BotSpielt() {
        Spieler bot = player("Bot_1", true);
        bot.setHand(new Hand(new ArrayList<>(List.of(new Tempura()))));
        SpielSession s = session("R1", List.of(bot));
        assertEquals(1, spielService.fuehreBotZuegeAus("R1"));
        assertEquals("REVEAL", s.getSpielStatus());
        spielService.forceStopGame("R1");
    }

    // ============================================================
    // continueSpiel
    // ============================================================

    @Test
    void testContinueSpiel_SpielBeendet_False() {
        session("R1", List.of(player("Ann", false), player("Bob", false)));
        spielService.forceStopGame("R1");
        assertFalse(spielService.continueSpiel("R1"));
    }

    @Test
    void testContinueSpiel_SessionNull_False() {
        assertFalse(spielService.continueSpiel("Ghost"));
    }

    @Test
    void testContinueSpiel_GameEnd_False() {
        SpielSession s = session("R1", List.of(player("Ann", false), player("Bob", false)));
        s.setSpielStatus("GAME_END");
        assertFalse(spielService.continueSpiel("R1"));
    }

    @Test
    void testContinueSpiel_KeineKartenFuerZug_False() {
        SpielSession s = session("R1", List.of(player("Ann", false), player("Bob", false)));
        s.setAktuellerZug(1);
        assertFalse(spielService.continueSpiel("R1")); // getKartenFuerZug leer
    }

    @Test
    void testContinueSpiel_NaechsterZug() {
        Spieler a = player("Ann", false);
        Spieler b = player("Bob", false);
        a.setHand(new Hand(new ArrayList<>(List.of(new Tempura(), new Sashimi()))));
        b.setHand(new Hand(new ArrayList<>(List.of(new Sashimi(), new Tempura()))));
        SpielSession s = session("R1", List.of(a, b));
        int zug = s.getAktuellerZug();
        s.karteWaehlen(a.getId(), "Tempura", zug);
        s.karteWaehlen(b.getId(), "Sashimi", zug);
        assertTrue(spielService.continueSpiel("R1"));
        assertEquals(zug + 1, s.getAktuellerZug());
        spielService.forceStopGame("R1");
    }

    @Test
    void testContinueSpiel_RundeBeendet_NeueRunde() {
        Spieler a = player("Ann", false);
        Spieler b = player("Bob", false);
        a.setHand(new Hand(new ArrayList<>())); // leere Haende -> Runde zu Ende
        b.setHand(new Hand(new ArrayList<>()));
        SpielSession s = session("R1", List.of(a, b));
        s.setAktuelleRunde(1);
        int zug = s.getAktuellerZug();
        s.karteWaehlen(a.getId(), "Tempura", zug);
        s.karteWaehlen(b.getId(), "Sashimi", zug);
        assertTrue(spielService.continueSpiel("R1"));
        assertEquals(2, s.getAktuelleRunde());
        spielService.forceStopGame("R1");
    }

    @Test
    void testContinueSpiel_LetzteRunde_SpielEnde() {
        Spieler a = player("Ann", false);
        Spieler b = player("Bob", false);
        a.setHand(new Hand(new ArrayList<>()));
        b.setHand(new Hand(new ArrayList<>()));
        SpielSession s = session("R1", List.of(a, b));
        s.setAktuelleRunde(3);
        int zug = s.getAktuellerZug();
        s.karteWaehlen(a.getId(), "Tempura", zug);
        s.karteWaehlen(b.getId(), "Sashimi", zug);
        assertTrue(spielService.continueSpiel("R1"));
        assertEquals("GAME_END", s.getSpielStatus());
        spielService.forceStopGame("R1");
    }

    // ============================================================
    // werteRundeAus / getKartenPunkte
    // ============================================================

    @Test
    void testWerteRundeAus_SessionNull() {
        assertDoesNotThrow(() -> spielService.werteRundeAus("Ghost"));
    }

    @Test
    void testWerteRundeAus_KeineKarten() {
        session("R1", List.of(player("Ann", false)));
        assertDoesNotThrow(() -> spielService.werteRundeAus("R1"));
    }

    @Test
    void testWerteRundeAus_AllePunktetypen() {
        Spieler thun = player("PThun", false);
        Spieler lachs = player("PLachs", false);
        Spieler ei = player("PEi", false);
        Spieler temp = player("PTempura", false);
        Spieler sash = player("PSashimi", false);
        Spieler maki3 = player("PMakiDrei", false);
        Spieler maki2 = player("PMakiZwei", false);
        Spieler maki1 = player("PMakiEins", false);
        Spieler nix = player("PNichts", false);
        List<Spieler> alle = List.of(thun, lachs, ei, temp, sash, maki3, maki2, maki1, nix);
        SpielSession s = session("R1", alle);

        Map<String, String> enthuellung = new LinkedHashMap<>();
        enthuellung.put("PThun", "Nigiri (THUNFISCH)");
        enthuellung.put("PLachs", "Nigiri (LACHS)");
        enthuellung.put("PEi", "Nigiri (EI)");
        enthuellung.put("PTempura", "Tempura");
        enthuellung.put("PSashimi", "Sashimi");
        enthuellung.put("PMakiDrei", "Maki 3 Rollen");
        enthuellung.put("PMakiZwei", "Maki 2 Rollen");
        enthuellung.put("PMakiEins", "Maki 1 Rolle");
        enthuellung.put("PNichts", "Wasabi");
        s.setGewaehlteKartenFuerEnthuellung(enthuellung);

        spielService.werteRundeAus("R1");

        assertEquals(3, thun.getPunkte());
        assertEquals(2, lachs.getPunkte());
        assertEquals(1, ei.getPunkte());
        assertEquals(5, temp.getPunkte());
        assertEquals(10, sash.getPunkte());
        assertEquals(6, maki3.getPunkte());
        assertEquals(3, maki2.getPunkte());
        assertEquals(0, maki1.getPunkte());
        assertEquals(0, nix.getPunkte());
    }

    // ============================================================
    // beendeSpiel
    // ============================================================

    @Test
    void testBeendeSpiel_BereitsBeendet_Null() {
        session("R1", List.of(player("Ann", false)));
        spielService.forceStopGame("R1"); // setzt spielBeendet
        assertNull(spielService.beendeSpiel("R1"));
    }

    @Test
    void testBeendeSpiel_SessionNull_Null() {
        assertNull(spielService.beendeSpiel("Ghost"));
    }

    @Test
    void testBeendeSpiel_OhneLobbyService_ErmitteltGewinner() {
        Spieler a = player("Ann", false);
        Spieler b = player("Bob", false);
        a.addPunkte(20);
        b.addPunkte(5);
        session("R1", List.of(a, b));
        String gewinner = spielService.beendeSpiel("R1");
        assertEquals("Ann", gewinner);
        assertEquals(1, a.getAnzahlGewonneneSpiel());
        assertEquals(1, a.getAnzahlGespielteSpiele());
    }

    @Test
    void testBeendeSpiel_MitLobbyService_Speichert() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        spielService.setLobbyService(lobby);
        Spieler a = player("Ann", false);
        a.addPunkte(10);
        session("R1", List.of(a));
        assertEquals("Ann", spielService.beendeSpiel("R1"));
        verify(lobby, atLeastOnce()).saveSpielerStats(any());
    }

    @Test
    void testBeendeSpiel_MitLobbyService_FehlerWirdGefangen() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        doThrow(new RuntimeException("db down")).when(lobby).saveSpielerStats(any());
        spielService.setLobbyService(lobby);
        Spieler a = player("Ann", false);
        a.addPunkte(10);
        session("R1", List.of(a));
        assertEquals("Ann", spielService.beendeSpiel("R1")); // Exception wird abgefangen
    }

    // ============================================================
    // getPunktestaende
    // ============================================================

    @Test
    void testGetPunktestaende_SessionNull_Leer() {
        assertTrue(spielService.getPunktestaende("Ghost").isEmpty());
    }

    @Test
    void testGetPunktestaende_Gueltig() {
        Spieler a = player("Ann", false);
        a.addPunkte(7);
        session("R1", List.of(a));
        assertEquals(7, spielService.getPunktestaende("R1").get("Ann"));
    }

    // ============================================================
    // getSpielStatus
    // ============================================================

    @Test
    void testGetSpielStatus_BeendetMitGameEnd() {
        Spieler a = player("Ann", false);
        a.addPunkte(10);
        session("R1", List.of(a));
        spielService.beendeSpiel("R1"); // spielBeendet=true, Status GAME_END, Session bleibt
        SpielStatusDTO dto = spielService.getSpielStatus("R1", "Ann");
        assertEquals("GAME_END", dto.status());
        assertEquals(10, dto.eigenePunkte());
    }

    @Test
    void testGetSpielStatus_BeendetOhneSession_NoGame() {
        session("R1", List.of(player("Ann", false)));
        spielService.forceStopGame("R1"); // spielBeendet=true, Session entfernt
        assertEquals("NO_GAME", spielService.getSpielStatus("R1", "Ann").status());
    }

    @Test
    void testGetSpielStatus_SessionNull_NoGame() {
        assertEquals("NO_GAME", spielService.getSpielStatus("Ghost", "Ann").status());
    }

    @Test
    void testGetSpielStatus_Laufend_MitSpieler() {
        Spieler a = player("Ann", false);
        a.setHand(new Hand(new ArrayList<>(List.of(new Tempura()))));
        a.addPunkte(4);
        SpielSession s = session("R1", List.of(a));
        s.setSpielStatus("WAITING");
        SpielStatusDTO dto = spielService.getSpielStatus("R1", "Ann");
        assertEquals("WAITING", dto.status());
        assertEquals(4, dto.eigenePunkte());
        assertEquals(1, dto.handKarten().size());
    }

    @Test
    void testGetSpielStatus_Laufend_UnbekannterSpieler() {
        session("R1", List.of(player("Ann", false)));
        SpielStatusDTO dto = spielService.getSpielStatus("R1", "Fremd");
        assertEquals(0, dto.eigenePunkte());
    }

    @Test
    void testGetSpielStatus_EinArgument_Delegiert() {
        session("R1", List.of(player("Ann", false)));
        assertNotNull(spielService.getSpielStatus("R1"));
    }
}
