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

class NetworkEdgeTest {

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
    // Tous les handlers - Tests de constructeurs
    // ============================================================

    @Test
    void testAddBotHandler_Constructor_WithService() {
        AddBotHandler handler = new AddBotHandler(lobbyService);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testAddBotHandler_Constructor_WithNull() {
        AddBotHandler handler = new AddBotHandler(null);
        assertNotNull(handler);
    }

    @Test
    void testBestSpielerHandler_Constructor() {
        BestSpielerHandler handler = new BestSpielerHandler(lobbyService);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testRoomHandler_Constructor() {
        RoomHandler handler = new RoomHandler(lobbyService);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testKartenWahlHandler_Constructor() {
        KartenWahlHandler handler = new KartenWahlHandler(spielController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testRemoveBotHandler_Constructor() {
        RemoveBotHandler handler = new RemoveBotHandler(lobbyService);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testSpielContinueHandler_Constructor() {
        SpielContinueHandler handler = new SpielContinueHandler(spielController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testSpielEndeHandler_Constructor() {
        SpielEndeHandler handler = new SpielEndeHandler(spielController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testSpielStatusHandler_Constructor() {
        SpielStatusHandler handler = new SpielStatusHandler(lobbyService);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testSpielHandler_Constructor() {
        SpielHandler handler = new SpielHandler(spielController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    // ============================================================
    // Authentication Handlers
    // ============================================================

    @Test
    void testLoginHandler_Constructor() {
        org.sushi.server.network.authentification.LoginHandler handler = 
            new org.sushi.server.network.authentification.LoginHandler(authController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testRegisterHandler_Constructor() {
        org.sushi.server.network.authentification.RegisterHandler handler = 
            new org.sushi.server.network.authentification.RegisterHandler(authController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testActivateAccountHandler_Constructor() {
        org.sushi.server.network.authentification.ActivateAccountHandler handler = 
            new org.sushi.server.network.authentification.ActivateAccountHandler(authController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    // ============================================================
    // Chat Handlers
    // ============================================================

    @Test
    void testChatSendHandler_Constructor() {
        org.sushi.server.network.chat.ChatSendHandler handler = 
            new org.sushi.server.network.chat.ChatSendHandler(chatController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testChatLastHandler_Constructor() {
        org.sushi.server.network.chat.ChatLastHandler handler = 
            new org.sushi.server.network.chat.ChatLastHandler(chatController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    @Test
    void testChatAllHandler_Constructor() {
        org.sushi.server.network.chat.ChatAllHandler handler = 
            new org.sushi.server.network.chat.ChatAllHandler(chatController);
        assertNotNull(handler);
        assertTrue(handler instanceof com.sun.net.httpserver.HttpHandler);
    }

    // ============================================================
    // Tests avec paramètres null pour tous les handlers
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
