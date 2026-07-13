package org.sushi.client.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the LobbyController class.
 * Tests lobby management functionality including room creation, joining, and deletion.
 */
@ExtendWith(MockitoExtension.class)
class LobbyControllerTest {

    @Mock
    private ClientVerbindung mockVerbindung;

    @Mock
    private LobbyService mockLobbyService;

    @Mock
    private ClientSession mockSession;

    @Mock
    private LobbyView mockView;

    private LobbyController controller;
    private SpielerDTO testSpieler;

    @BeforeEach
    void setUp() {
        testSpieler = new SpielerDTO("testUser", SpielerStatus.ONLINE);
        controller = new LobbyController(mockVerbindung, testSpieler, mockLobbyService, mockSession);
        controller.setView(mockView);
    }

    // ============================================================
    // CONSTRUCTOR TESTS
    // ============================================================

    @Test
    void testConstructor() {
        assertNotNull(controller);
    }

    @Test
    void testSetView() {
        LobbyView newView = mock(LobbyView.class);
        controller.setView(newView);
        assertNotNull(controller);
    }

    // ============================================================
    // NAVIGATION TESTS
    // ============================================================

    @Test
    void testGoBack() {
        when(mockView.getStage()).thenReturn(mock(javafx.stage.Stage.class));
        controller.goBack();
        verify(mockView, times(1)).getStage();
    }

    @Test
    void testGoBackWithNullView() {
        controller.setView(null);
        assertDoesNotThrow(() -> controller.goBack());
    }

    @Test
    void testLogout() {
        assertDoesNotThrow(() -> controller.logout());
    }

    // ============================================================
    // ROOM MANAGEMENT TESTS
    // ============================================================

    @Test
    void testOnViewReady() {
        // This will attempt to load rooms and top 10
        // We just verify it doesn't throw exceptions
        assertDoesNotThrow(() -> controller.onViewReady());
    }

    @Test
    void testCreateRoom() {
        // Test that create room dialog is triggered
        // This is UI-dependent, we just verify no exception
        assertDoesNotThrow(() -> controller.createRoom());
    }

    @Test
    void testJoinRoom() {
        assertDoesNotThrow(() -> controller.joinRoom("TestRoom"));
    }

    @Test
    void testJoinRoomWithNullName() {
        assertDoesNotThrow(() -> controller.joinRoom(null));
    }

    @Test
    void testDeleteRoom() {
        // Test with a room name
        assertDoesNotThrow(() -> controller.deleteRoom("TestRoom"));
    }

    @Test
    void testDeleteRoomWithNullName() {
        assertDoesNotThrow(() -> controller.deleteRoom(null));
    }

    @Test
    void testStartGame() {
        assertDoesNotThrow(() -> controller.startGame("TestRoom"));
    }

    @Test
    void testStartGameWithNullName() {
        assertDoesNotThrow(() -> controller.startGame(null));
    }

    // ============================================================
    // LOADING TESTS
    // ============================================================

    @Test
    void testLoadRoomsFromServer() {
        assertDoesNotThrow(() -> controller.loadRoomsFromServer());
    }

    @Test
    void testLoadTop10() {
        assertDoesNotThrow(() -> controller.loadTop10());
    }

    // ============================================================
    // GETTER TESTS
    // ============================================================

    @Test
    void testGetAktuellerSpieler() {
        SpielerDTO result = controller.getAktuellerSpieler();
        assertNotNull(result);
        assertEquals("testUser", result.benutzername());
    }

    @Test
    void testGetSession() {
        ClientSession result = controller.getSession();
        assertNotNull(result);
        assertEquals(mockSession, result);
    }

    @Test
    void testGetChatClientService() {
        // ChatClientService should be null by default
        assertNull(controller.getChatClientService());
    }
}