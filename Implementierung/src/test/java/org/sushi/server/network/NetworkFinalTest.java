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

class NetworkFinalTest {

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
    // Tous les handlers avec constructeurs
    // ============================================================

    @Test
    void testAllHandlers_Constructors() {
        // Main handlers
        assertNotNull(new AddBotHandler(lobbyService));
        assertNotNull(new BestSpielerHandler(lobbyService));
        assertNotNull(new RoomHandler(lobbyService));
        assertNotNull(new KartenWahlHandler(spielController));
        assertNotNull(new RemoveBotHandler(lobbyService));
        assertNotNull(new SpielContinueHandler(spielController));
        assertNotNull(new SpielEndeHandler(spielController));
        assertNotNull(new SpielStatusHandler(lobbyService));
        assertNotNull(new SpielHandler(spielController));

        // Authentication handlers
        assertNotNull(new org.sushi.server.network.authentification.LoginHandler(authController));
        assertNotNull(new org.sushi.server.network.authentification.RegisterHandler(authController));
        assertNotNull(new org.sushi.server.network.authentification.ActivateAccountHandler(authController));

        // Chat handlers
        assertNotNull(new org.sushi.server.network.chat.ChatSendHandler(chatController));
        assertNotNull(new org.sushi.server.network.chat.ChatLastHandler(chatController));
        assertNotNull(new org.sushi.server.network.chat.ChatAllHandler(chatController));
    }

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

    @Test
    void testAllHandlers_InstanceOfHttpHandler() {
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
