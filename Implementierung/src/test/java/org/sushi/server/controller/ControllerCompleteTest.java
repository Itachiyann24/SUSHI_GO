package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.dto.*;
import org.sushi.util.Json;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ControllerCompleteTest {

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
    // AuthController - Tests
    // ============================================================

    @Test
    void testAuthController_Login_Valid() {
        LoginDTO dto = new LoginDTO("testUser", "password123");
        String response = authController.login(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testAuthController_Login_Invalid() {
        LoginDTO dto = new LoginDTO("", "");
        String response = authController.login(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testAuthController_Login_WithNull() {
        String response = authController.login(null);
        assertNotNull(response);
    }

    @Test
    void testAuthController_Register_Valid() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", "/avatar.png");
        String response = authController.register(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testAuthController_Register_Invalid() {
        RegisterDTO dto = new RegisterDTO("", "", "", "", "", null);
        String response = authController.register(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testAuthController_Register_WithNull() {
        String response = authController.register(null);
        assertNotNull(response);
    }

    @Test
    void testAuthController_Logout_Valid() {
        LoginDTO dto = new LoginDTO("testUser", null);
        String response = authController.logout(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testAuthController_Logout_Invalid() {
        String response = authController.logout(null);
        assertNotNull(response);
    }

    @Test
    void testAuthController_ActivateAccount_Valid() {
        String response = authController.activateAccount("token:validToken");
        assertNotNull(response);
    }

    @Test
    void testAuthController_ActivateAccount_Invalid() {
        String response = authController.activateAccount("invalid");
        assertNotNull(response);
    }

    @Test
    void testAuthController_ActivateAccount_WithNull() {
        String response = authController.activateAccount(null);
        assertNotNull(response);
    }

    // ============================================================
    // ChatController - Tests
    // ============================================================

    @Test
    void testChatController_SendMessage_Valid() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello World", LocalDateTime.now(), "room1"
        );
        String response = chatController.sendMessage(Json.toJson(msg));
        assertNotNull(response);
    }

    @Test
    void testChatController_SendMessage_Invalid() {
        String response = chatController.sendMessage("invalid");
        assertNotNull(response);
    }

    @Test
    void testChatController_SendMessage_WithNull() {
        String response = chatController.sendMessage(null);
        assertNotNull(response);
    }

    @Test
    void testChatController_GetLastMessage_Valid() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", LocalDateTime.now(), "testRoom"
        );
        chatController.sendMessage(Json.toJson(msg));
        String response = chatController.getLastMessage("testRoom");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetLastMessage_Empty() {
        String response = chatController.getLastMessage("inexistant");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetLastMessage_WithNull() {
        String response = chatController.getLastMessage(null);
        assertNotNull(response);
    }

    @Test
    void testChatController_GetAllMessages_Valid() {
        String response = chatController.getAllMessages("testRoom");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetAllMessages_Empty() {
        String response = chatController.getAllMessages("inexistant");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetAllMessages_WithNull() {
        String response = chatController.getAllMessages(null);
        assertNotNull(response);
    }

    // ============================================================
    // SpielController - Tests
    // ============================================================

    @Test
    void testSpielController_WaehleKarte_Valid() {
        KartenWahlDTO dto = new KartenWahlDTO("TestRaum", "Spieler1", 0, "Maki", 1, 1);
        String response = spielController.waehleKarte(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testSpielController_WaehleKarte_Invalid() {
        String response = spielController.waehleKarte("invalid");
        assertNotNull(response);
    }

    @Test
    void testSpielController_WaehleKarte_WithNull() {
        String response = spielController.waehleKarte(null);
        assertNotNull(response);
    }

    @Test
    void testSpielController_ContinueSpiel_Valid() {
        String json = "{\"raumName\":\"TestRaum\"}";
        String response = spielController.continueSpiel(json);
        assertNotNull(response);
    }

    @Test
    void testSpielController_ContinueSpiel_Invalid() {
        String response = spielController.continueSpiel("invalid");
        assertNotNull(response);
    }

    @Test
    void testSpielController_ContinueSpiel_WithNull() {
        String response = spielController.continueSpiel(null);
        assertNotNull(response);
    }

    @Test
    void testSpielController_BeendeSpiel_Valid() {
        String json = "{\"raumName\":\"TestRaum\"}";
        String response = spielController.beendeSpiel(json);
        assertNotNull(response);
    }

    @Test
    void testSpielController_BeendeSpiel_Invalid() {
        String response = spielController.beendeSpiel("invalid");
        assertNotNull(response);
    }

    @Test
    void testSpielController_IsSessionActive() {
        assertFalse(spielController.isSessionActive("TestRaum"));
    }

    @Test
    void testSpielController_GetSession() {
        assertNull(spielController.getSession("TestRaum"));
    }

    @Test
    void testSpielController_FuehreBotZuegeAus() {
        int result = spielController.fuehreBotZuegeAus("TestRaum");
        assertEquals(0, result);
    }
}
