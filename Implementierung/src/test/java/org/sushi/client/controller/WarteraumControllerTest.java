package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sushi.client.gui.WarteraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WarteraumControllerTest {

    private ClientVerbindung verbindungMock;
    private WarteraumView viewMock;
    private LobbyService lobbyServiceMock;
    private ClientSession sessionMock;
    private SpielerDTO spielerDTO;

    private Button addBotButton;
    private Stage stageMock;
    private WarteraumController controller;

    @BeforeAll
    static void initJavaFX() throws InterruptedException {
        // Solutionner le problème d'incompatibilité Byte Buddy avec Java 21+ / Java 23
        System.setProperty("net.bytebuddy.experimental", "true");

        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
            latch.await(5, TimeUnit.SECONDS);
        } catch (IllegalStateException e) {
            if (e.getMessage().contains("Toolkit already initialized")) {
                latch.countDown();
            } else {
                throw e;
            }
        }
    }

    @BeforeEach
    void setUp() throws InterruptedException {
        verbindungMock = mock(ClientVerbindung.class);
        viewMock = mock(WarteraumView.class);
        lobbyServiceMock = mock(LobbyService.class);
        sessionMock = mock(ClientSession.class);
        stageMock = mock(Stage.class);

        spielerDTO = new SpielerDTO(1, "Pascal", "pascal@sushi.de", 1000, SpielerStatus.ONLINE, null);

        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            addBotButton = new Button();
            latch.countDown();
        });
        latch.await(2, TimeUnit.SECONDS);

        when(viewMock.getAddBotButton()).thenReturn(addBotButton);
        when(viewMock.getStage()).thenReturn(stageMock);
        when(sessionMock.getBenutzername()).thenReturn("Pascal");

        controller = new WarteraumController(verbindungMock, spielerDTO, "TestRaum", true, lobbyServiceMock, sessionMock);
        controller.setView(viewMock);
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        if (controller != null) {
            controller.stopPolling();
        }
        Thread.sleep(100);
    }

    @Test
    void testInitAndGetters() {
        assertTrue(controller.isHost());
        controller.onStop();
    }

    @Test
    void testStartRoomPolling_Success() throws Exception {
        String jsonResponse = "[{"
                + "\"name\":\"TestRaum\","
                + "\"maxSpieler\":4,"
                + "\"host\":{\"id\":1,\"benutzername\":\"Pascal\",\"email\":\"pascal@sushi.de\",\"punkte\":1000,\"status\":\"ONLINE\"},"
                + "\"spielerList\":[{\"id\":1,\"benutzername\":\"Pascal\",\"email\":\"pascal@sushi.de\",\"punkte\":1000,\"status\":\"ONLINE\"}]"
                + "}]";

        when(verbindungMock.get("/rooms/list")).thenReturn(jsonResponse);

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(viewMock).setRoomInfo(eq("TestRaum"), anyInt(), anyInt());

        controller.startPolling();

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        verify(viewMock).updateSpielerListe(anyList());
    }

    @Test
    void testStartRoomPolling_Exception() throws Exception {
        when(verbindungMock.get("/rooms/list")).thenThrow(new RuntimeException("Network Error"));

        controller.startPolling();
        Thread.sleep(200);

        assertDoesNotThrow(() -> controller.stopPolling());
    }

    @Test
    void testStartGameStatusPolling_TriggersOpenSpielView() throws Exception {
        String statusJson = "{\"status\":\"WAITING\",\"raumName\":\"TestRaum\"}";
        when(verbindungMock.get(contains("/spiel/status"))).thenReturn(statusJson);

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(stageMock).close();

        controller.startPolling();

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        verify(stageMock).close();
    }

    @Test
    void testStartGameStatusPolling_MalformedJsonFallback() throws Exception {
        String rawBadJsonButValidContent = "!!! {\"status\":\"NEW_ROUND\"} !!!";
        when(verbindungMock.get(contains("/spiel/status"))).thenReturn(rawBadJsonButValidContent);

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(stageMock).close();

        controller.startPolling();

        assertTrue(latch.await(3, TimeUnit.SECONDS));
    }

    @Test
    void testStartGame_AsHost_Success() throws Exception {
        when(verbindungMock.post(eq("/rooms/start"), anyString())).thenReturn("SUCCESS");

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(viewMock).showInfo("Spiel wird gestartet!");

        controller.startGame();

        assertTrue(latch.await(2, TimeUnit.SECONDS));
    }

    @Test
    void testStartGame_AsHost_Error() throws Exception {
        when(verbindungMock.post(eq("/rooms/start"), anyString())).thenThrow(new RuntimeException("Server Error"));

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(viewMock).showError(contains("Fehler beim Starten"));

        controller.startGame();

        assertTrue(latch.await(2, TimeUnit.SECONDS));
    }

    @Test
    void testStartGame_AsNonHost() throws InterruptedException {
        WarteraumController nonHostController = new WarteraumController(
                verbindungMock, spielerDTO, "TestRaum", false, lobbyServiceMock, sessionMock
        );
        nonHostController.setView(viewMock);

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(viewMock).showError("Nur der Host kann das Spiel starten!");

        nonHostController.startGame();

        assertTrue(latch.await(2, TimeUnit.SECONDS));
        verify(viewMock).showError("Nur der Host kann das Spiel starten!");
    }

    @Test
    void testLeaveRoom() throws Exception {
        when(verbindungMock.post(eq("/rooms/leave"), anyString())).thenReturn("LEFT");

        controller.leaveRoom();

        Thread.sleep(200);
        verify(verbindungMock).post(eq("/rooms/leave"), anyString());
    }

    @Test
    void testAddBot_AsHost_Success() throws Exception {
        when(verbindungMock.post(eq("/rooms/addBot"), anyString())).thenReturn("BOT_ADDED");

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(viewMock).showInfo("Bot wurde hinzugefuegt!");

        controller.addBot("HARD");

        assertTrue(latch.await(2, TimeUnit.SECONDS));
    }

    @Test
    void testAddBot_AsNonHost() throws InterruptedException {
        WarteraumController nonHostController = new WarteraumController(
                verbindungMock, spielerDTO, "TestRaum", false, lobbyServiceMock, sessionMock
        );
        nonHostController.setView(viewMock);

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(viewMock).showError("Nur der Host kann Bots hinzufuegen!");

        nonHostController.addBot("EASY");

        assertTrue(latch.await(2, TimeUnit.SECONDS));
        verify(viewMock).showError("Nur der Host kann Bots hinzufuegen!");
    }

    @Test
    void testRemoveBot_AsHost_Success() throws Exception {
        when(verbindungMock.post(eq("/rooms/removeBot"), anyString())).thenReturn("BOT_REMOVED");

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(viewMock).showInfo("Bot R2D2 wurde entfernt!");

        controller.removeBot("R2D2");

        assertTrue(latch.await(2, TimeUnit.SECONDS));
    }

    @Test
    void testRemoveBot_AsNonHost() throws InterruptedException {
        WarteraumController nonHostController = new WarteraumController(
                verbindungMock, spielerDTO, "TestRaum", false, lobbyServiceMock, sessionMock
        );
        nonHostController.setView(viewMock);

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(viewMock).showError("Nur der Host kann Bots entfernen!");

        nonHostController.removeBot("C3PO");

        assertTrue(latch.await(2, TimeUnit.SECONDS));
        verify(viewMock).showError("Nur der Host kann Bots entfernen!");
    }
}