package org.sushi.server.network;

import org.junit.jupiter.api.*;
import org.sushi.server.service.LobbyService;
import org.sushi.server.controller.SpielController;
import org.sushi.server.controller.AuthController;
import org.sushi.server.controller.ChatController;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import static org.junit.jupiter.api.Assertions.*;

class NetworkSimpleTest {

    private LobbyService lobbyService;
    private AuthController authController;
    private ChatController chatController;
    private SpielController spielController;

    @BeforeEach
    void setUp() {
        lobbyService = new LobbyService(null, null, null);
        authController = new AuthController(new AuthService(null));
        chatController = new ChatController(new ChatService(null));
        spielController = new SpielController(null);
    }

    @Test
    void testAddBotHandler() {
        AddBotHandler handler = new AddBotHandler(lobbyService);
        assertNotNull(handler);
    }

    @Test
    void testBestSpielerHandler() {
        BestSpielerHandler handler = new BestSpielerHandler(lobbyService);
        assertNotNull(handler);
    }

    @Test
    void testRoomHandler() {
        RoomHandler handler = new RoomHandler(lobbyService);
        assertNotNull(handler);
    }

    @Test
    void testKartenWahlHandler() {
        KartenWahlHandler handler = new KartenWahlHandler(spielController);
        assertNotNull(handler);
    }

    @Test
    void testRemoveBotHandler() {
        RemoveBotHandler handler = new RemoveBotHandler(lobbyService);
        assertNotNull(handler);
    }

    @Test
    void testSpielContinueHandler() {
        SpielContinueHandler handler = new SpielContinueHandler(spielController);
        assertNotNull(handler);
    }

    @Test
    void testSpielEndeHandler() {
        SpielEndeHandler handler = new SpielEndeHandler(spielController);
        assertNotNull(handler);
    }

    @Test
    void testSpielStatusHandler() {
        SpielStatusHandler handler = new SpielStatusHandler(lobbyService);
        assertNotNull(handler);
    }

    @Test
    void testSpielHandler() {
        SpielHandler handler = new SpielHandler(spielController);
        assertNotNull(handler);
    }
}
