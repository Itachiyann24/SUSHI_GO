package org.sushi.server.service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ServiceSimpleTest {

    @Test
    @DisplayName("Devrait créer un AuthService")
    void testAuthService() {
        AuthService authService = new AuthService(null);
        assertNotNull(authService);
    }

    @Test
    @DisplayName("Devrait créer un ChatService")
    void testChatService() {
        ChatService chatService = new ChatService(null);
        assertNotNull(chatService);
    }

    @Test
    @DisplayName("Devrait créer un BestSpielerService")
    void testBestSpielerService() {
        BestSpielerService service = new BestSpielerService(null);
        assertNotNull(service);
    }

    @Test
    @DisplayName("Devrait créer un RaumService")
    void testRaumService() {
        RaumService service = new RaumService(null, null);
        assertNotNull(service);
    }

    @Test
    @DisplayName("Devrait créer un LobbyService")
    void testLobbyService() {
        LobbyService lobbyService = new LobbyService(null, null, null);
        assertNotNull(lobbyService);
        assertNotNull(lobbyService.getSpielService());
    }

    @Test
    @DisplayName("Devrait créer un SpielService")
    void testSpielService() {
        SpielService spielService = new SpielService();
        assertNotNull(spielService);
    }
}
