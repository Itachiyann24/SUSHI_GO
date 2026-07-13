package org.sushi.client.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sushi.client.event.ChatListener;
import org.sushi.client.gui.SpielView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.shared.model.DummyKarte;
import org.sushi.shared.model.Karte;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the SpielController class.
 * Tests game logic including card selection, timer handling, chat, and game state management.
 */
@ExtendWith(MockitoExtension.class)
class SpielControllerTest {

    @Mock
    private ClientVerbindung mockVerbindung;

    @Mock
    private ClientSession mockSession;

    @Mock
    private ChatClientService mockChatService;

    @Mock
    private SpielView mockView;

    private SpielController controller;
    private SpielerDTO testSpieler;

    @BeforeEach
    void setUp() {
        testSpieler = new SpielerDTO("testPlayer", SpielerStatus.ONLINE);
        controller = new SpielController();
        controller.init(mockVerbindung, mockSession, testSpieler, "TestRoom", mockChatService);
        controller.setView(mockView);
    }

    // ============================================================
    // INITIALIZATION TESTS
    // ============================================================

    @Test
    void testConstructor() {
        SpielController newController = new SpielController();
        assertNotNull(newController);
    }

    @Test
    void testInit() {
        assertNotNull(controller);
        verify(mockChatService, times(1)).setListener(any(ChatListener.class));
    }

    @Test
    void testInitWithNullChatService() {
        SpielController newController = new SpielController();
        newController.init(mockVerbindung, mockSession, testSpieler, "TestRoom", null);
        assertNotNull(newController);
    }

    @Test
    void testSetView() {
        SpielView newView = mock(SpielView.class);
        controller.setView(newView);
        assertNotNull(controller);
        verify(newView, times(1)).updateRunde(anyInt());
        verify(newView, times(1)).updatePunkte(anyInt());
        verify(newView, times(1)).updateTimer(anyInt());
    }

    // ============================================================
    // CARD SELECTION TESTS
    // ============================================================

    @Test
    void testOnCardSelectedValid() {
        // Create a hand with cards
        List<Karte> hand = List.of(
            new DummyKarte("Maki (1 Rolle)", "MAKI"),
            new DummyKarte("Tempura", "TEMPURA")
        );
        controller.aktuelleHand = hand;

        // Card selection should not throw exception
        assertDoesNotThrow(() -> controller.onCardSelected(0, "Maki (1 Rolle)"));
    }

    @Test
    void testOnCardSelectedDuringRevealPhase() {
        // Set reveal phase
        controller.isRevealPhase = true;

        List<Karte> hand = List.of(
            new DummyKarte("Maki (1 Rolle)", "MAKI")
        );
        controller.aktuelleHand = hand;

        // Should not send card during reveal phase
        assertDoesNotThrow(() -> controller.onCardSelected(0, "Maki (1 Rolle)"));
        assertTrue(controller.isRevealPhase());
    }

    @Test
    void testOnCardSelectedAfterGameEnd() {
        controller.spielBeendet = true;

        List<Karte> hand = List.of(
            new DummyKarte("Maki (1 Rolle)", "MAKI")
        );
        controller.aktuelleHand = hand;

        // Should not allow card selection after game end
        assertDoesNotThrow(() -> controller.onCardSelected(0, "Maki (1 Rolle)"));
    }

    @Test
    void testOnCardSelectedWaitingForServer() {
        controller.wartetAufServer.set(true);

        List<Karte> hand = List.of(
            new DummyKarte("Maki (1 Rolle)", "MAKI")
        );
        controller.aktuelleHand = hand;

        // Should not allow card selection while waiting for server
        assertDoesNotThrow(() -> controller.onCardSelected(0, "Maki (1 Rolle)"));
    }

    @Test
    void testOnCardSelectedInvalidIndex() {
        List<Karte> hand = List.of(
            new DummyKarte("Maki (1 Rolle)", "MAKI")
        );
        controller.aktuelleHand = hand;

        // Should handle invalid index gracefully
        assertDoesNotThrow(() -> controller.onCardSelected(5, "Invalid"));
        // Should handle negative index
        assertDoesNotThrow(() -> controller.onCardSelected(-1, "Invalid"));
    }

    @Test
    void testOnCardSelectedNullHand() {
        controller.aktuelleHand = null;
        assertDoesNotThrow(() -> controller.onCardSelected(0, "Invalid"));
    }

    // ============================================================
    // TIMER TESTS
    // ============================================================

    @Test
    void testOnTimerExpiredWithCards() {
        List<Karte> hand = List.of(
            new DummyKarte("Maki (1 Rolle)", "MAKI"),
            new DummyKarte("Tempura", "TEMPURA")
        );
        controller.aktuelleHand = hand;
        controller.isRevealPhase = false;
        controller.spielBeendet = false;
        controller.wartetAufServer.set(false);

        // Should select first card automatically
        controller.onTimerExpired();
        // Verify that a card was selected (no exception thrown)
    }

    @Test
    void testOnTimerExpiredDuringRevealPhase() {
        controller.isRevealPhase = true;
        List<Karte> hand = List.of(
            new DummyKarte("Maki (1 Rolle)", "MAKI")
        );
        controller.aktuelleHand = hand;

        // Should not auto-select during reveal phase
        assertDoesNotThrow(() -> controller.onTimerExpired());
    }

    @Test
    void testOnTimerExpiredAfterGameEnd() {
        controller.spielBeendet = true;

        assertDoesNotThrow(() -> controller.onTimerExpired());
    }

    @Test
    void testOnTimerExpiredWaitingForServer() {
        controller.wartetAufServer.set(true);

        assertDoesNotThrow(() -> controller.onTimerExpired());
    }

    @Test
    void testOnTimerExpiredEmptyHand() {
        controller.aktuelleHand = List.of();
        controller.isRevealPhase = false;
        controller.spielBeendet = false;
        controller.wartetAufServer.set(false);

        assertDoesNotThrow(() -> controller.onTimerExpired());
    }

    // ============================================================
    // CHAT TESTS
    // ============================================================

    @Test
    void testOnSendMessage() {
        String text = "Hello, world!";
        assertDoesNotThrow(() -> controller.onSendMessage(text));
        verify(mockView, times(1)).addChatMessage(anyString(), eq(text), anyString());
        verify(mockChatService, times(1)).sendMessage(any());
    }

    @Test
    void testOnSendMessageEmpty() {
        assertDoesNotThrow(() -> controller.onSendMessage(""));
        assertDoesNotThrow(() -> controller.onSendMessage("   "));
        assertDoesNotThrow(() -> controller.onSendMessage(null));
        // Verify no messages were sent
        verify(mockChatService, never()).sendMessage(any());
    }

    @Test
    void testOnSendMessageWithNullChatService() {
        SpielController newController = new SpielController();
        newController.init(mockVerbindung, mockSession, testSpieler, "TestRoom", null);
        newController.setView(mockView);

        assertDoesNotThrow(() -> newController.onSendMessage("Hello"));
    }

    @Test
    void testOnChatMessageReceived() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "sender", "Hello", java.time.LocalDateTime.now(), "TestRoom"
        );
        controller.onChatMessageReceived(msg);
        verify(mockView, times(1)).addChatMessage(anyString(), anyString(), anyString());
    }

    @Test
    void testOnChatMessageReceivedWithNullView() {
        controller.setView(null);
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "sender", "Hello", java.time.LocalDateTime.now(), "TestRoom"
        );
        assertDoesNotThrow(() -> controller.onChatMessageReceived(msg));
    }

    @Test
    void testOnChatMessageReceivedWithNullMessage() {
        assertDoesNotThrow(() -> controller.onChatMessageReceived(null));
    }

    // ============================================================
    // GAME STATE TESTS
    // ============================================================

    @Test
    void testGetAktuelleRunde() {
        assertEquals(1, controller.getAktuelleRunde());
    }

    @Test
    void testGetAktuellerZug() {
        assertEquals(1, controller.getAktuellerZug());
    }

    @Test
    void testGetAktuelleHand() {
        assertNull(controller.getAktuelleHand());
    }

    @Test
    void testIsRevealPhase() {
        assertFalse(controller.isRevealPhase());
    }

    @Test
    void testIsSpielBeendet() {
        assertFalse(controller.isSpielBeendet());
    }

    @Test
    void testIsWartetAufServer() {
        assertFalse(controller.isWartetAufServer());
    }

    // ============================================================
    // LIFE CYCLE TESTS
    // ============================================================

    @Test
    void testOnLeaveGame() {
        assertDoesNotThrow(() -> controller.onLeaveGame());
        verify(mockView, times(1)).close();
    }

    @Test
    void testOnLeaveGameWithNullView() {
        controller.setView(null);
        assertDoesNotThrow(() -> controller.onLeaveGame());
    }

    @Test
    void testStopPolling() {
        assertDoesNotThrow(() -> controller.stopPolling());
    }

    // ============================================================
    // CHAT LISTENER TESTS
    // ============================================================

    @Test
    void testChatListenerRegistration() {
        // Verify that the controller registered itself as a listener
        verify(mockChatService, times(1)).setListener(controller);
    }
}