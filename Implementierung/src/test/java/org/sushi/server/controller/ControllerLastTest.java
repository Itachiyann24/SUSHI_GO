package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.dto.*;
import org.sushi.util.Json;
import static org.junit.jupiter.api.Assertions.*;

class ControllerLastTest {

    @Test
    void testAuthController_Login() {
        AuthController c = new AuthController(new AuthService(null));
        LoginDTO dto = new LoginDTO("test", "pass");
        String response = c.login(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testAuthController_Register() {
        AuthController c = new AuthController(new AuthService(null));
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        String response = c.register(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testChatController_SendMessage() {
        ChatController c = new ChatController(new ChatService(new ChatRepository()));
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        String response = c.sendMessage(Json.toJson(msg));
        assertNotNull(response);
    }

    @Test
    void testChatController_GetAll() {
        ChatController c = new ChatController(new ChatService(new ChatRepository()));
        String response = c.getAllMessages("room1");
        assertNotNull(response);
    }

    @Test
    void testSpielController_WaehleKarte() {
        SpielController c = new SpielController(null);
        String response = c.waehleKarte("{}");
        assertNotNull(response);
    }
}
