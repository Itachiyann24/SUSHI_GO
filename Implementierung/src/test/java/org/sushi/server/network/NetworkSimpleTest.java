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

class NetworkSimpleTest {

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

    // ============================================================
    // Authentication Handlers
    // ============================================================

    @Test
    void testLoginHandler() {
        org.sushi.server.network.authentification.LoginHandler handler = 
            new org.sushi.server.network.authentification.LoginHandler(authController);
        assertNotNull(handler);
    }

    @Test
    void testRegisterHandler() {
        org.sushi.server.network.authentification.RegisterHandler handler = 
            new org.sushi.server.network.authentification.RegisterHandler(authController);
        assertNotNull(handler);
    }

    @Test
    void testActivateAccountHandler() {
        org.sushi.server.network.authentification.ActivateAccountHandler handler = 
            new org.sushi.server.network.authentification.ActivateAccountHandler(authController);
        assertNotNull(handler);
    }

    // ============================================================
    // Chat Handlers
    // ============================================================

    @Test
    void testChatSendHandler() {
        org.sushi.server.network.chat.ChatSendHandler handler = 
            new org.sushi.server.network.chat.ChatSendHandler(chatController);
        assertNotNull(handler);
    }

    @Test
    void testChatLastHandler() {
        org.sushi.server.network.chat.ChatLastHandler handler = 
            new org.sushi.server.network.chat.ChatLastHandler(chatController);
        assertNotNull(handler);
    }

    @Test
    void testChatAllHandler() {
        org.sushi.server.network.chat.ChatAllHandler handler = 
            new org.sushi.server.network.chat.ChatAllHandler(chatController);
        assertNotNull(handler);
    }

    // ============================================================
    // Tests avec null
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

    // ============================================================
    // Vérification des interfaces
    // ============================================================

    @Test
    void testAllHandlers_ImplementHttpHandler() {
        assertTrue(new AddBotHandler(lobbyService) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new BestSpielerHandler(lobbyService) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new RoomHandler(lobbyService) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new KartenWahlHandler(spielController) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new RemoveBotHandler(lobbyService) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new SpielContinueHandler(spielController) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new SpielEndeHandler(spielController) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new SpielStatusHandler(lobbyService) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new SpielHandler(spielController) instanceof com.sun.net.httpserver.HttpHandler);

        assertTrue(new org.sushi.server.network.authentification.LoginHandler(authController) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new org.sushi.server.network.authentification.RegisterHandler(authController) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new org.sushi.server.network.authentification.ActivateAccountHandler(authController) instanceof com.sun.net.httpserver.HttpHandler);

        assertTrue(new org.sushi.server.network.chat.ChatSendHandler(chatController) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new org.sushi.server.network.chat.ChatLastHandler(chatController) instanceof com.sun.net.httpserver.HttpHandler);
        assertTrue(new org.sushi.server.network.chat.ChatAllHandler(chatController) instanceof com.sun.net.httpserver.HttpHandler);
    }
}
