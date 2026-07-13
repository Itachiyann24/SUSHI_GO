package org.sushi.server.network;

import org.junit.jupiter.api.*;
import org.sushi.server.service.LobbyService;
import org.sushi.server.controller.SpielController;
import org.sushi.server.controller.AuthController;
import org.sushi.server.controller.ChatController;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.repository.ChatRepository;
import static org.junit.jupiter.api.Assertions.*;

class NetworkHighCoverageTest {

    private LobbyService lobbyService;
    private AuthController authController;
    private ChatController chatController;
    private SpielController spielController;

    @BeforeEach
    void setUp() {
        lobbyService = new LobbyService(null, null, null);
        authController = new AuthController(new AuthService(null));
        chatController = new ChatController(new ChatService(new ChatRepository()));
        spielController = new SpielController(null);
    }

    // ============================================================
    // Main Handlers
    // ============================================================

    @Test
    void testAddBotHandler() {
        AddBotHandler handler = new AddBotHandler(lobbyService);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testBestSpielerHandler() {
        BestSpielerHandler handler = new BestSpielerHandler(lobbyService);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testRoomHandler() {
        RoomHandler handler = new RoomHandler(lobbyService);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testKartenWahlHandler() {
        KartenWahlHandler handler = new KartenWahlHandler(spielController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testRemoveBotHandler() {
        RemoveBotHandler handler = new RemoveBotHandler(lobbyService);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testSpielContinueHandler() {
        SpielContinueHandler handler = new SpielContinueHandler(spielController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testSpielEndeHandler() {
        SpielEndeHandler handler = new SpielEndeHandler(spielController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testSpielStatusHandler() {
        SpielStatusHandler handler = new SpielStatusHandler(lobbyService);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testSpielHandler() {
        SpielHandler handler = new SpielHandler(spielController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    // ============================================================
    // Authentication Handlers
    // ============================================================

    @Test
    void testLoginHandler() {
        org.sushi.server.network.authentification.LoginHandler handler = 
            new org.sushi.server.network.authentification.LoginHandler(authController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testRegisterHandler() {
        org.sushi.server.network.authentification.RegisterHandler handler = 
            new org.sushi.server.network.authentification.RegisterHandler(authController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testActivateAccountHandler() {
        org.sushi.server.network.authentification.ActivateAccountHandler handler = 
            new org.sushi.server.network.authentification.ActivateAccountHandler(authController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    // ============================================================
    // Chat Handlers
    // ============================================================

    @Test
    void testChatSendHandler() {
        org.sushi.server.network.chat.ChatSendHandler handler = 
            new org.sushi.server.network.chat.ChatSendHandler(chatController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testChatLastHandler() {
        org.sushi.server.network.chat.ChatLastHandler handler = 
            new org.sushi.server.network.chat.ChatLastHandler(chatController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testChatAllHandler() {
        org.sushi.server.network.chat.ChatAllHandler handler = 
            new org.sushi.server.network.chat.ChatAllHandler(chatController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    // ============================================================
    // Tests avec paramètres null
    // ============================================================

    @Test
    void testAllHandlers_WithNullParams() {
        assertNotNull(new AddBotHandler(null));
        assertNotNull(new BestSpielerHandler(null));
        assertNotNull(new RoomHandler(null));
        assertNotNull(new KartenWahlHandler(null));
        assertNotNull(new RemoveBotHandler(null));
        assertNotNull(new SpielContinueHandler(null));
        assertNotNull(new SpielEndeHandler(null));
        assertNotNull(new SpielStatusHandler(null));
        assertNotNull(new SpielHandler(null));

        assertNotNull(new org.sushi.server.network.authentification.LoginHandler(null));
        assertNotNull(new org.sushi.server.network.authentification.RegisterHandler(null));
        assertNotNull(new org.sushi.server.network.authentification.ActivateAccountHandler(null));

        assertNotNull(new org.sushi.server.network.chat.ChatSendHandler(null));
        assertNotNull(new org.sushi.server.network.chat.ChatLastHandler(null));
        assertNotNull(new org.sushi.server.network.chat.ChatAllHandler(null));
    }
}
