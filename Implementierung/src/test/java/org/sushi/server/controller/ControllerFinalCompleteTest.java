package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.dto.*;
import org.sushi.util.Json;
import static org.junit.jupiter.api.Assertions.*;

class ControllerFinalCompleteTest {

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
    // AuthController - Tests supplémentaires
    // ============================================================

    @Test
    void testAuthController_Login_WithValidCredentials() {
        LoginDTO dto = new LoginDTO("testUser", "password123");
        String response = authController.login(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testAuthController_Login_WithNullUsername() {
        LoginDTO dto = new LoginDTO(null, "password123");
        String response = authController.login(Json.toJson(dto));
        assertNotNull(response);
        assertTrue(response.contains("ungueltige Eingaben"));
    }

    @Test
    void testAuthController_Register_WithValidData() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        String response = authController.register(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testAuthController_Register_WithInvalidData() {
        RegisterDTO dto = new RegisterDTO("", "", "", "", "", null);
        String response = authController.register(Json.toJson(dto));
        assertNotNull(response);
        assertTrue(response.contains("Ungueltige Eingaben"));
    }

    @Test
    void testAuthController_Logout_WithValidUser() {
        LoginDTO dto = new LoginDTO("testUser", null);
        String response = authController.logout(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testAuthController_ActivateAccount_WithToken() {
        String response = authController.activateAccount("token:validToken");
        assertNotNull(response);
    }

    @Test
    void testAuthController_ActivateAccount_WithNullToken() {
        String response = authController.activateAccount(null);
        assertNotNull(response);
        assertTrue(response.contains("Ungueltiger Token"));
    }

    // ============================================================
    // ChatController - Tests supplémentaires
    // ============================================================

    @Test
    void testChatController_SendMessage_WithValidMessage() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        String response = chatController.sendMessage(Json.toJson(msg));
        assertNotNull(response);
    }

    @Test
    void testChatController_SendMessage_WithEmptyMessage() {
        String response = chatController.sendMessage("{}");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetLastMessage_Valid() {
        String response = chatController.getLastMessage("room1");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetAllMessages_Valid() {
        String response = chatController.getAllMessages("room1");
        assertNotNull(response);
    }

    // ============================================================
    // SpielController - Tests supplémentaires
    // ============================================================

    @Test
    void testSpielController_WaehleKarte_WithDTO() {
        KartenWahlDTO dto = new KartenWahlDTO("TestRaum", "Spieler1", 0, "Maki", 1, 1);
        String response = spielController.waehleKarte(Json.toJson(dto));
        assertNotNull(response);
    }

    @Test
    void testSpielController_ContinueSpiel_WithDTO() {
        String json = "{\"raumName\":\"TestRaum\"}";
        String response = spielController.continueSpiel(json);
        assertNotNull(response);
    }

    @Test
    void testSpielController_BeendeSpiel_WithDTO() {
        String json = "{\"raumName\":\"TestRaum\"}";
        String response = spielController.beendeSpiel(json);
        assertNotNull(response);
    }
}
