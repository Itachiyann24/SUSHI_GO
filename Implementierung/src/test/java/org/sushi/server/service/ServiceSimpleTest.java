package org.sushi.server.service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ServiceSimpleTest {

    @Test
    void testAuthService() {
        AuthService service = new AuthService(null);
        assertNotNull(service);
    }

    @Test
    void testChatService() {
        ChatService service = new ChatService(null);
        assertNotNull(service);
    }

    @Test
    void testBestSpielerService() {
        BestSpielerService service = new BestSpielerService(null);
        assertNotNull(service);
    }

    @Test
    void testRaumService() {
        RaumService service = new RaumService(null, null);
        assertNotNull(service);
    }

    @Test
    void testLobbyService() {
        LobbyService service = new LobbyService(null, null, null);
        assertNotNull(service);
        assertNotNull(service.getSpielService());
    }

    @Test
    void testSpielService() {
        SpielService service = new SpielService();
        assertNotNull(service);
    }

    @Test
    void testAuthService_Logout() {
        AuthService service = new AuthService(null);
        assertDoesNotThrow(() -> service.logout("test"));
    }
}
