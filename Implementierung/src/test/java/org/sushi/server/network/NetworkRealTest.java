package org.sushi.server.network;

import org.junit.jupiter.api.Test;
import org.sushi.server.controller.AuthController;
import org.sushi.server.controller.ChatController;
import org.sushi.server.controller.SpielController;
import org.sushi.server.network.authentification.ActivateAccountHandler;
import org.sushi.server.network.authentification.LoginHandler;
import org.sushi.server.network.authentification.RegisterHandler;
import org.sushi.server.network.chat.ChatAllHandler;
import org.sushi.server.network.chat.ChatLastHandler;
import org.sushi.server.network.chat.ChatSendHandler;
import org.sushi.server.service.LobbyService;
import org.sushi.server.service.SpielService;
import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.model.SpielSession;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NetworkRealTest {

    private Spieler realSpieler(String name) {
        return new Spieler(name, "Vor", "Nach", "geheim123", name + "@mail.com");
    }

    // ============================================================
    // AddBotHandler
    // ============================================================

    @Test
    void testAddBot_WrongMethod() throws IOException {
        LobbyService lobby = mock(LobbyService.class);
        TestHttpExchange ex = new TestHttpExchange("GET", "/rooms/addBot", null);
        new AddBotHandler(lobby).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testAddBot_Success() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.addBot(anyString(), anyString(), any())).thenReturn(realSpieler("Bot_1"));
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/addBot",
                "{\"raumName\":\"R\",\"host\":\"h\",\"botType\":\"EASY\"}");
        new AddBotHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
        assertTrue(ex.getResponseText().contains("Bot_1"));
    }

    @Test
    void testAddBot_InvalidDto() throws IOException {
        LobbyService lobby = mock(LobbyService.class);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/addBot", "{}");
        new AddBotHandler(lobby).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testAddBot_IllegalArgument() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.addBot(anyString(), anyString(), any()))
                .thenThrow(new IllegalArgumentException("nope"));
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/addBot",
                "{\"raumName\":\"R\",\"host\":\"h\",\"botType\":\"EASY\"}");
        new AddBotHandler(lobby).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testAddBot_InternalError() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.addBot(anyString(), anyString(), any()))
                .thenThrow(new RuntimeException("boom"));
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/addBot",
                "{\"raumName\":\"R\",\"host\":\"h\",\"botType\":\"EASY\"}");
        new AddBotHandler(lobby).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    // ============================================================
    // RemoveBotHandler
    // ============================================================

    @Test
    void testRemoveBot_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("GET", "/rooms/removeBot", null);
        new RemoveBotHandler(mock(LobbyService.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testRemoveBot_Success() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.removeBot(anyString(), anyString(), anyString())).thenReturn(true);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/removeBot",
                "{\"raumName\":\"R\",\"host\":\"h\",\"botName\":\"Bot_1\"}");
        new RemoveBotHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testRemoveBot_NotRemoved() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.removeBot(anyString(), anyString(), anyString())).thenReturn(false);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/removeBot",
                "{\"raumName\":\"R\",\"host\":\"h\",\"botName\":\"Bot_1\"}");
        new RemoveBotHandler(lobby).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testRemoveBot_InvalidDto() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/removeBot", "{}");
        new RemoveBotHandler(mock(LobbyService.class)).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testRemoveBot_InternalError() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.removeBot(anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("boom"));
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/removeBot",
                "{\"raumName\":\"R\",\"host\":\"h\",\"botName\":\"Bot_1\"}");
        new RemoveBotHandler(lobby).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    // ============================================================
    // BestSpielerHandler
    // ============================================================

    @Test
    void testBestSpieler_WrongRoute() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("POST", "/bestspieler", null);
        new BestSpielerHandler(mock(LobbyService.class)).handle(ex);
        assertEquals(404, ex.getStatusCode());
    }

    @Test
    void testBestSpieler_Success() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.getBestenliste()).thenReturn(List.of(new BestSpieler("A", 5)));
        TestHttpExchange ex = new TestHttpExchange("GET", "/bestspieler", null);
        new BestSpielerHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testBestSpieler_Error() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.getBestenliste()).thenThrow(new RuntimeException("db"));
        TestHttpExchange ex = new TestHttpExchange("GET", "/bestspieler", null);
        new BestSpielerHandler(lobby).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    // ============================================================
    // RoomHandler
    // ============================================================

    private Spielraum mockRaum() {
        Spielraum raum = mock(Spielraum.class);
        when(raum.getName()).thenReturn("Raum1");
        when(raum.getMaxSpieler()).thenReturn(4);
        when(raum.isPrivat()).thenReturn(false);
        when(raum.getPassWort()).thenReturn("pw");
        when(raum.getRaumId()).thenReturn("r1");
        when(raum.getHostId()).thenReturn("h1");
        return raum;
    }

    @Test
    void testRoom_CreateSuccess() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        Spieler host = realSpieler("host");
        Spielraum raum = mockRaum();
        when(lobby.getSpielerByBenutzername("host")).thenReturn(host);
        when(lobby.erstelleSpielraum(anyString(), anyInt(), any(), any(), anyInt()))
                .thenReturn(raum);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/create",
                "{\"raumName\":\"Raum1\",\"passwort\":\"pw\",\"maxSpieler\":4,\"timer\":30,\"host\":\"host\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testRoom_CreateHostNull() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.getSpielerByBenutzername(anyString())).thenReturn(null);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/create",
                "{\"raumName\":\"Raum1\",\"passwort\":\"pw\",\"maxSpieler\":4,\"timer\":30,\"host\":\"host\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testRoom_CreateInternalError() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.getSpielerByBenutzername(anyString())).thenThrow(new RuntimeException("boom"));
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/create",
                "{\"raumName\":\"Raum1\",\"passwort\":\"pw\",\"maxSpieler\":4,\"timer\":30,\"host\":\"host\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    @Test
    void testRoom_JoinSuccess() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        Spieler user = realSpieler("user");
        Spielraum raum = mockRaum();
        when(lobby.getSpielerByBenutzername("user")).thenReturn(user);
        when(lobby.getSpielraumByName("Raum1")).thenReturn(raum);
        when(lobby.beitreten(anyString(), anyString(), any())).thenReturn(true);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/join",
                "{\"raumName\":\"Raum1\",\"benutzername\":\"user\",\"passwort\":\"pw\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testRoom_JoinSpielerNull() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.getSpielerByBenutzername(anyString())).thenReturn(null);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/join",
                "{\"raumName\":\"Raum1\",\"benutzername\":\"user\",\"passwort\":\"pw\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testRoom_JoinRaumNull() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.getSpielerByBenutzername("user")).thenReturn(realSpieler("user"));
        when(lobby.getSpielraumByName(anyString())).thenReturn(null);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/join",
                "{\"raumName\":\"Raum1\",\"benutzername\":\"user\",\"passwort\":\"pw\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testRoom_JoinFailed() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        Spieler user = realSpieler("user");
        Spielraum raum = mockRaum();
        when(lobby.getSpielerByBenutzername("user")).thenReturn(user);
        when(lobby.getSpielraumByName("Raum1")).thenReturn(raum);
        when(lobby.beitreten(anyString(), anyString(), any())).thenReturn(false);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/join",
                "{\"raumName\":\"Raum1\",\"benutzername\":\"user\",\"passwort\":\"pw\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testRoom_ListSuccess() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        Spielraum raum = mockRaum();
        when(lobby.getAllSpielraeume()).thenReturn(List.of(raum));
        when(lobby.getSpielerById("h1")).thenReturn(realSpieler("host"));
        when(lobby.getMemberOfTheRoom("r1")).thenReturn(List.of(realSpieler("host")));
        TestHttpExchange ex = new TestHttpExchange("GET", "/rooms/list", null);
        new RoomHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testRoom_ListNull() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.getAllSpielraeume()).thenReturn(null);
        TestHttpExchange ex = new TestHttpExchange("GET", "/rooms/list", null);
        new RoomHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
        assertEquals("[]", ex.getResponseText());
    }

    @Test
    void testRoom_DeleteSuccess() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.loescheSpielraum(anyString(), anyString())).thenReturn(true);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/delete",
                "{\"raumName\":\"Raum1\",\"host\":\"host\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testRoom_StartSuccess() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.starteSpiel(anyString(), anyString())).thenReturn(true);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/start",
                "{\"raumName\":\"Raum1\",\"host\":\"host\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testRoom_StartFailed() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.starteSpiel(anyString(), anyString())).thenReturn(false);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/start",
                "{\"raumName\":\"Raum1\",\"host\":\"host\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testRoom_AddBotSuccess() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.addBot(anyString(), anyString(), any())).thenReturn(realSpieler("Bot_1"));
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/addBot",
                "{\"raumName\":\"Raum1\",\"host\":\"host\",\"botType\":\"EASY\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testRoom_AddBotInvalid() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/addBot", "{}");
        new RoomHandler(mock(LobbyService.class)).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testRoom_RemoveBotSuccess() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.removeBot(anyString(), anyString(), anyString())).thenReturn(true);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/removeBot",
                "{\"raumName\":\"Raum1\",\"host\":\"host\",\"botName\":\"Bot_1\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testRoom_RemoveBotFailed() throws Exception {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.removeBot(anyString(), anyString(), anyString())).thenReturn(false);
        TestHttpExchange ex = new TestHttpExchange("POST", "/rooms/removeBot",
                "{\"raumName\":\"Raum1\",\"host\":\"host\",\"botName\":\"Bot_1\"}");
        new RoomHandler(lobby).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testRoom_UnknownPath() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("GET", "/rooms/unknown", null);
        new RoomHandler(mock(LobbyService.class)).handle(ex);
        assertEquals(404, ex.getStatusCode());
    }

    // ============================================================
    // KartenWahlHandler
    // ============================================================

    @Test
    void testKartenWahl_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/waehleKarte", null);
        new KartenWahlHandler(mock(SpielController.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testKartenWahl_EmptyBody() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/waehleKarte", "   ");
        new KartenWahlHandler(mock(SpielController.class)).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testKartenWahl_NotJson() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/waehleKarte", "not-json");
        new KartenWahlHandler(mock(SpielController.class)).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testKartenWahl_ControllerNull() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/waehleKarte", "{\"a\":1}");
        new KartenWahlHandler(null).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    @Test
    void testKartenWahl_Success() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.waehleKarte(anyString())).thenReturn("{\"ok\":true}");
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/waehleKarte", "{\"a\":1}");
        new KartenWahlHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testKartenWahl_ControllerThrows() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.waehleKarte(anyString())).thenThrow(new RuntimeException("x"));
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/waehleKarte", "{\"a\":1}");
        new KartenWahlHandler(controller).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    // ============================================================
    // SpielContinueHandler
    // ============================================================

    @Test
    void testSpielContinue_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/continue", null);
        new SpielContinueHandler(mock(SpielController.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testSpielContinue_Success() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.continueSpiel(anyString())).thenReturn("{\"ok\":true}");
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/continue", "{\"raumName\":\"R\"}");
        new SpielContinueHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testSpielContinue_Throws() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.continueSpiel(anyString())).thenThrow(new RuntimeException("x"));
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/continue", "{\"raumName\":\"R\"}");
        new SpielContinueHandler(controller).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    // ============================================================
    // SpielEndeHandler
    // ============================================================

    @Test
    void testSpielEnde_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/ende", null);
        new SpielEndeHandler(mock(SpielController.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testSpielEnde_Success() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.beendeSpiel(anyString())).thenReturn("{\"gewinner\":\"A\"}");
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/ende", "{\"raumName\":\"R\"}");
        new SpielEndeHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testSpielEnde_Throws() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.beendeSpiel(anyString())).thenThrow(new RuntimeException("x"));
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/ende", "{\"raumName\":\"R\"}");
        new SpielEndeHandler(controller).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    // ============================================================
    // SpielHandler
    // ============================================================

    @Test
    void testSpielHandler_WaehleKarte() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.waehleKarte(anyString())).thenReturn("{\"ok\":true}");
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/waehleKarte", "{\"a\":1}");
        new SpielHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testSpielHandler_WaehleKarteThrows() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.waehleKarte(anyString())).thenThrow(new RuntimeException("x"));
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/waehleKarte", "{\"a\":1}");
        new SpielHandler(controller).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    @Test
    void testSpielHandler_StatusWithQuery() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.getSpielStatus(anyString())).thenReturn("{\"status\":\"X\"}");
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status?raum=Raum1", null);
        new SpielHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testSpielHandler_StatusEncodedQuery() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.getSpielStatus(any())).thenReturn("{\"status\":\"X\"}");
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status?raum=Mein%20Raum", null);
        new SpielHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testSpielHandler_StatusNoQuery() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.getSpielStatus(nullable(String.class))).thenReturn("{\"status\":\"X\"}");
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status", null);
        new SpielHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testSpielHandler_StatusThrows() throws IOException {
        SpielController controller = mock(SpielController.class);
        when(controller.getSpielStatus(anyString())).thenThrow(new RuntimeException("x"));
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status?raum=Raum1", null);
        new SpielHandler(controller).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    @Test
    void testSpielHandler_Unknown() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("DELETE", "/spiel/foo", null);
        new SpielHandler(mock(SpielController.class)).handle(ex);
        assertEquals(404, ex.getStatusCode());
    }

    // ============================================================
    // SpielStatusHandler
    // ============================================================

    @Test
    void testSpielStatus_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("POST", "/spiel/status", null);
        new SpielStatusHandler(mock(LobbyService.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testSpielStatus_MissingRaumName() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status", null);
        new SpielStatusHandler(mock(LobbyService.class)).handle(ex);
        assertEquals(400, ex.getStatusCode());
    }

    @Test
    void testSpielStatus_NoActiveSession() throws IOException {
        LobbyService lobby = mock(LobbyService.class);
        SpielService spielService = mock(SpielService.class);
        when(lobby.getSpielService()).thenReturn(spielService);
        when(spielService.isSessionActive("Raum1")).thenReturn(false);
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status?raumName=Raum1", null);
        new SpielStatusHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
        assertTrue(ex.getResponseText().contains("NO_GAME"));
    }

    @Test
    void testSpielStatus_SessionNull() throws IOException {
        LobbyService lobby = mock(LobbyService.class);
        SpielService spielService = mock(SpielService.class);
        when(lobby.getSpielService()).thenReturn(spielService);
        when(spielService.isSessionActive("Raum1")).thenReturn(true);
        when(spielService.getSessionByName("Raum1")).thenReturn(null);
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status?raumName=Raum1", null);
        new SpielStatusHandler(lobby).handle(ex);
        assertEquals(404, ex.getStatusCode());
    }

    private SpielSession baseSession(String status) {
        SpielSession session = mock(SpielSession.class);
        when(session.getSpielStatus()).thenReturn(status);
        when(session.getSpieler()).thenReturn(new HashMap<>());
        when(session.getSpielerAnzahl()).thenReturn(2);
        when(session.getAktuellerZug()).thenReturn(0);
        when(session.getAktuelleRunde()).thenReturn(1);
        when(session.getTimerSekunden()).thenReturn(0);
        return session;
    }

    @Test
    void testSpielStatus_PlayingGeneral() throws IOException {
        LobbyService lobby = mock(LobbyService.class);
        SpielService spielService = mock(SpielService.class);
        SpielSession session = baseSession("PLAYING");
        when(lobby.getSpielService()).thenReturn(spielService);
        when(spielService.isSessionActive("Raum1")).thenReturn(true);
        when(spielService.getSessionByName("Raum1")).thenReturn(session);
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status?raumName=Raum1", null);
        new SpielStatusHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testSpielStatus_WaitingAllChosen() throws IOException {
        LobbyService lobby = mock(LobbyService.class);
        SpielService spielService = mock(SpielService.class);
        SpielSession session = baseSession("WAITING");
        when(session.getAnzahlGewaehlt(0)).thenReturn(2);
        when(session.getAktuelleKartenMitNamen()).thenReturn(Map.of("s1", "Maki"));
        when(lobby.getSpielService()).thenReturn(spielService);
        when(spielService.isSessionActive("Raum1")).thenReturn(true);
        when(spielService.getSessionByName("Raum1")).thenReturn(session);
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status?raumName=Raum1", null);
        new SpielStatusHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testSpielStatus_Reveal() throws IOException {
        LobbyService lobby = mock(LobbyService.class);
        SpielService spielService = mock(SpielService.class);
        SpielSession session = baseSession("REVEAL");
        when(session.getGewaehlteKartenFuerEnthuellung()).thenReturn(null);
        when(session.getAktuelleKartenMitNamen()).thenReturn(Map.of("s1", "Maki"));
        when(lobby.getSpielService()).thenReturn(spielService);
        when(spielService.isSessionActive("Raum1")).thenReturn(true);
        when(spielService.getSessionByName("Raum1")).thenReturn(session);
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status?raumName=Raum1", null);
        new SpielStatusHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testSpielStatus_WithSpielerName() throws IOException {
        LobbyService lobby = mock(LobbyService.class);
        SpielService spielService = mock(SpielService.class);
        SpielSession session = baseSession("PLAYING");
        when(lobby.getSpielService()).thenReturn(spielService);
        when(spielService.isSessionActive("Raum1")).thenReturn(true);
        when(spielService.getSessionByName("Raum1")).thenReturn(session);
        when(spielService.getSpielStatus("Raum1", "user"))
                .thenReturn(new SpielStatusDTO("PLAYING", 1, 0, 0, Map.of(), null, null, 0));
        TestHttpExchange ex = new TestHttpExchange("GET",
                "/spiel/status?raumName=Raum1&spielerName=user", null);
        new SpielStatusHandler(lobby).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testSpielStatus_Exception() throws IOException {
        LobbyService lobby = mock(LobbyService.class);
        when(lobby.getSpielService()).thenThrow(new RuntimeException("boom"));
        TestHttpExchange ex = new TestHttpExchange("GET", "/spiel/status?raumName=Raum1", null);
        new SpielStatusHandler(lobby).handle(ex);
        assertEquals(500, ex.getStatusCode());
    }

    // ============================================================
    // Chat-Handler
    // ============================================================

    @Test
    void testChatAll_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("POST", "/chat/all", null);
        new ChatAllHandler(mock(ChatController.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testChatAll_WithQuery() throws IOException {
        ChatController controller = mock(ChatController.class);
        when(controller.getAllMessages("Raum1")).thenReturn("[]");
        TestHttpExchange ex = new TestHttpExchange("GET", "/chat/all?roomName=Raum1", null);
        new ChatAllHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testChatAll_NoQuery() throws IOException {
        ChatController controller = mock(ChatController.class);
        when(controller.getAllMessages("")).thenReturn("[]");
        TestHttpExchange ex = new TestHttpExchange("GET", "/chat/all", null);
        new ChatAllHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testChatLast_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("POST", "/chat/last", null);
        new ChatLastHandler(mock(ChatController.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testChatLast_RaumName() throws IOException {
        ChatController controller = mock(ChatController.class);
        when(controller.getLastMessage("Raum1")).thenReturn("{}");
        TestHttpExchange ex = new TestHttpExchange("GET", "/chat/last?raumName=Raum1", null);
        new ChatLastHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testChatLast_RoomId() throws IOException {
        ChatController controller = mock(ChatController.class);
        when(controller.getLastMessage("R99")).thenReturn("{}");
        TestHttpExchange ex = new TestHttpExchange("GET", "/chat/last?roomId=R99", null);
        new ChatLastHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testChatSend_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("GET", "/chat/send", null);
        new ChatSendHandler(mock(ChatController.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testChatSend_Success() throws IOException {
        ChatController controller = mock(ChatController.class);
        when(controller.sendMessage(anyString())).thenReturn("{\"ok\":true}");
        TestHttpExchange ex = new TestHttpExchange("POST", "/chat/send", "{\"text\":\"hi\"}");
        new ChatSendHandler(controller).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    // ============================================================
    // Auth-Handler
    // ============================================================

    @Test
    void testLogin_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("GET", "/auth/login", null);
        new LoginHandler(mock(AuthController.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testLogin_Success() throws IOException {
        AuthController auth = mock(AuthController.class);
        when(auth.login(anyString())).thenReturn("{\"ok\":true}");
        TestHttpExchange ex = new TestHttpExchange("POST", "/auth/login", "{\"user\":\"a\"}");
        new LoginHandler(auth).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testRegister_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("GET", "/auth/register", null);
        new RegisterHandler(mock(AuthController.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testRegister_Success() throws IOException {
        AuthController auth = mock(AuthController.class);
        when(auth.register(anyString())).thenReturn("{\"ok\":true}");
        TestHttpExchange ex = new TestHttpExchange("POST", "/auth/register", "{\"user\":\"a\"}");
        new RegisterHandler(auth).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }

    @Test
    void testActivate_WrongMethod() throws IOException {
        TestHttpExchange ex = new TestHttpExchange("GET", "/auth/activate", null);
        new ActivateAccountHandler(mock(AuthController.class)).handle(ex);
        assertEquals(405, ex.getStatusCode());
    }

    @Test
    void testActivate_Success() throws IOException {
        AuthController auth = mock(AuthController.class);
        when(auth.activateAccount(anyString())).thenReturn("{\"ok\":true}");
        TestHttpExchange ex = new TestHttpExchange("POST", "/auth/activate", "token123");
        new ActivateAccountHandler(auth).handle(ex);
        assertEquals(200, ex.getStatusCode());
    }
}
