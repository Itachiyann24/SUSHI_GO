package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.repository.ChatRepository;
import static org.junit.jupiter.api.Assertions.*;

class ControllerSimpleTest {

    @Test
    void testAuthController() {
        AuthController c = new AuthController(new AuthService(null));
        assertNotNull(c);
    }

    @Test
    void testChatController() {
        ChatController c = new ChatController(new ChatService(new ChatRepository()));
        assertNotNull(c);
    }

    @Test
    void testSpielController() {
        SpielController c = new SpielController(null);
        assertNotNull(c);
    }

    @Test
    void testAuthController_LoginEmpty() {
        AuthController c = new AuthController(new AuthService(null));
        String response = c.login("");
        assertNotNull(response);
    }

    @Test
    void testAuthController_RegisterEmpty() {
        AuthController c = new AuthController(new AuthService(null));
        String response = c.register("");
        assertNotNull(response);
    }

    @Test
    void testAuthController_LogoutEmpty() {
        AuthController c = new AuthController(new AuthService(null));
        String response = c.logout("");
        assertNotNull(response);
    }

    @Test
    void testChatController_SendEmpty() {
        ChatController c = new ChatController(new ChatService(new ChatRepository()));
        String response = c.sendMessage("");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetLastEmpty() {
        ChatController c = new ChatController(new ChatService(new ChatRepository()));
        String response = c.getLastMessage("");
        assertNotNull(response);
    }

    @Test
    void testSpielController_IsSessionActive() {
        SpielController c = new SpielController(null);
        assertFalse(c.isSessionActive("TestRaum"));
    }

    @Test
    void testSpielController_GetSession() {
        SpielController c = new SpielController(null);
        assertNull(c.getSession("TestRaum"));
    }
}
