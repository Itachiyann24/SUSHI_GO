package org.sushi.client.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sushi.client.gui.WarteraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the WarteraumController class.
 * Tests waiting room functionality including game start, bot management, and room leaving.
 */
@ExtendWith(MockitoExtension.class)
class WarteraumControllerTest {

    @Mock
    private ClientVerbindung mockVerbindung;

    @Mock
    private LobbyService mockLobbyService;

    @Mock
    private ClientSession mockSession;

    @Mock
    private WarteraumView mockView;

    private WarteraumController controller;
    private SpielerDTO testSpieler;

    @BeforeEach
    void setUp() {
        testSpieler = new SpielerDTO("testUser", SpielerStatus.ONLINE);
        controller = new WarteraumController(mockVerbindung, testSpieler, "TestRoom", true, mockLobbyService, mockSession);
        controller.setView(mockView);
    }

    // ============================================================
    // CONSTRUCTOR TESTS
    // ============================================================

    @Test
    void testConstructor() {
        assertNotNull(controller);
        assertTrue(controller.isHost());
    }

    @Test
    void testConstructorNotHost() {
        WarteraumController nonHost = new WarteraumController(
            mockVerbindung, testSpieler, "TestRoom", false, mockLobbyService, mockSession
        );
        assertNotNull(nonHost);
        assertFalse(nonHost.isHost());
    }

    @Test
    void testSetView() {
        WarteraumView newView = mock(WarteraumView.class);
        controller.setView(newView);
        assertNotNull(controller);
    }

    // ============================================================
    // POLLING TESTS
    // ============================================================

    @Test
    void testStartPolling() {
        assertDoesNotThrow(() -> controller.startPolling());
    }

    @Test
    void testStopPolling() {
        assertDoesNotThrow(() -> controller.stopPolling());
    }

    @Test
    void testOnStop() {
        assertDoesNotThrow(() -> controller.onStop());
    }

    // ============================================================
    // GAME CONTROL TESTS
    // ============================================================

    @Test
    void testStartGameAsHost() {
        assertDoesNotThrow(() -> controller.startGame());
    }

    @Test
    void testStartGameAsNonHost() {
        WarteraumController nonHost = new WarteraumController(
            mockVerbindung, testSpieler, "TestRoom", false, mockLobbyService, mockSession
        );
        nonHost.setView(mockView);
        nonHost.startGame();
        verify(mockView, times(1)).showError(anyString());
    }

    // ============================================================
    // ROOM MANAGEMENT TESTS
    // ============================================================

    @Test
    void testLeaveRoom() {
        when(mockView.getStage()).thenReturn(mock(javafx.stage.Stage.class));
        assertDoesNotThrow(() -> controller.leaveRoom());
    }

    @Test
    void testLeaveRoomWithNullView() {
        controller.setView(null);
        assertDoesNotThrow(() -> controller.leaveRoom());
    }

    // ============================================================
    // BOT MANAGEMENT TESTS
    // ============================================================

    @Test
    void testAddBotAsHost() {
        assertDoesNotThrow(() -> controller.addBot("Einfach"));
    }

    @Test
    void testAddBotAsNonHost() {
        WarteraumController nonHost = new WarteraumController(
            mockVerbindung, testSpieler, "TestRoom", false, mockLobbyService, mockSession
        );
        nonHost.setView(mockView);
        nonHost.addBot("Einfach");
        verify(mockView, times(1)).showError(anyString());
    }

    @Test
    void testAddBotWithNullType() {
        assertDoesNotThrow(() -> controller.addBot(null));
    }

    @Test
    void testRemoveBotAsHost() {
        assertDoesNotThrow(() -> controller.removeBot("Bot_1"));
    }

    @Test
    void testRemoveBotAsNonHost() {
        WarteraumController nonHost = new WarteraumController(
            mockVerbindung, testSpieler, "TestRoom", false, mockLobbyService, mockSession
        );
        nonHost.setView(mockView);
        nonHost.removeBot("Bot_1");
        verify(mockView, times(1)).showError(anyString());
    }

    @Test
    void testRemoveBotWithNullName() {
        assertDoesNotThrow(() -> controller.removeBot(null));
    }

    // ============================================================
    // GETTER TESTS
    // ============================================================

    @Test
    void testIsHost() {
        assertTrue(controller.isHost());
    }
}