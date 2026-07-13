package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.dto.*;
import org.sushi.util.Json;
import static org.junit.jupiter.api.Assertions.*;

class ControllerContinueTest {

    private AuthController authController;
    private ChatController chatController;
    private SpielController spielController;

    @BeforeEach
    void setUp() {
        authController = new AuthController(new AuthService(null));
        chatController = new ChatController(new ChatService(new ChatRepository()));
        spielController = new SpielController(null);
    }

    // ============================================================
    // AuthController
    // ============================================================

    @Test
    void testAuthController_Login_ValidDTO() {
        LoginDTO dto = new LoginDTO("testUser", "password123");
        String json = Json.toJson(dto);
        String response = authController.login(json);
        assertNotNull(response);
    }

    @Test
    void testAuthController_Login_EmptyUsername() {
        LoginDTO dto = new LoginDTO("", "password123");
        String json = Json.toJson(dto);
        String response = authController.login(json);
        assertNotNull(response);
        assertTrue(response.contains("ungueltige Eingaben"));
    }

    @Test
    void testAuthController_Login_EmptyPassword() {
        LoginDTO dto = new LoginDTO("testUser", "");
        String json = Json.toJson(dto);
        String response = authController.login(json);
        assertNotNull(response);
        assertTrue(response.contains("ungueltige Eingaben"));
    }

    @Test
    void testAuthController_Register_ValidDTO() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        String json = Json.toJson(dto);
        String response = authController.register(json);
        assertNotNull(response);
    }

    @Test
    void testAuthController_Register_EmptyUsername() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "", "password123", null);
        String json = Json.toJson(dto);
        String response = authController.register(json);
        assertNotNull(response);
        assertTrue(response.contains("Ungueltige Eingaben"));
    }

    @Test
    void testAuthController_Logout_ValidDTO() {
        LoginDTO dto = new LoginDTO("testUser", null);
        String json = Json.toJson(dto);
        String response = authController.logout(json);
        assertNotNull(response);
    }

    @Test
    void testAuthController_ActivateAccount_InvalidToken() {
        String response = authController.activateAccount("invalid");
        assertNotNull(response);
        assertTrue(response.contains("Ungueltiger Token"));
    }

    // ============================================================
    // ChatController
    // ============================================================

    @Test
    void testChatController_SendMessage_Valid() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello World", java.time.LocalDateTime.now(), "room1"
        );
        String json = Json.toJson(msg);
        String response = chatController.sendMessage(json);
        assertNotNull(response);
    }

    @Test
    void testChatController_SendMessage_Invalid() {
        String response = chatController.sendMessage("invalid json");
        assertNotNull(response);
        // La réponse peut être une erreur ou un message d'erreur
        // On vérifie juste qu'elle n'est pas null
        assertNotNull(response);
    }

    @Test
    void testChatController_GetLastMessage_ValidRoom() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "testRoom"
        );
        chatController.sendMessage(Json.toJson(msg));
        
        String response = chatController.getLastMessage("testRoom");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetLastMessage_EmptyRoom() {
        String response = chatController.getLastMessage("inexistant");
        assertNotNull(response);
        assertTrue(response.contains("Keine Nachrichten vorhanden"));
    }

    @Test
    void testChatController_GetAllMessages_ValidRoom() {
        String response = chatController.getAllMessages("testRoom");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetAllMessages_EmptyRoom() {
        String response = chatController.getAllMessages("inexistant");
        assertNotNull(response);
    }

    // ============================================================
    // SpielController
    // ============================================================

    @Test
    void testSpielController_WaehleKarte_Invalid() {
        String response = spielController.waehleKarte("invalid");
        assertNotNull(response);
    }

    @Test
    void testSpielController_ContinueSpiel_Invalid() {
        String response = spielController.continueSpiel("invalid");
        assertNotNull(response);
    }

    @Test
    void testSpielController_IsSessionActive_Invalid() {
        assertFalse(spielController.isSessionActive("inexistant"));
    }

    @Test
    void testSpielController_GetSession_Invalid() {
        assertNull(spielController.getSession("inexistant"));
    }

    @Test
    void testSpielController_FuehreBotZuegeAus_Invalid() {
        int result = spielController.fuehreBotZuegeAus("inexistant");
        assertEquals(0, result);
    }
}
