package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.service.AuthService;
import org.sushi.server.service.ChatService;
import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.dto.*;
import org.sushi.util.Json;
import static org.junit.jupiter.api.Assertions.*;

class ControllerFinalPushTest {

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
    void testAuthController_Login_WithValidDTO() {
        LoginDTO dto = new LoginDTO("testUser", "password123");
        String json = Json.toJson(dto);
        String response = authController.login(json);
        assertNotNull(response);
    }

    @Test
    void testAuthController_Login_WithEmptyFields() {
        LoginDTO dto = new LoginDTO("", "");
        String json = Json.toJson(dto);
        String response = authController.login(json);
        assertNotNull(response);
        assertTrue(response.contains("ungueltige Eingaben"));
    }

    @Test
    void testAuthController_Register_WithValidDTO() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        String json = Json.toJson(dto);
        String response = authController.register(json);
        assertNotNull(response);
    }

    @Test
    void testAuthController_Register_WithAvatar() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", "/avatar.png");
        String json = Json.toJson(dto);
        String response = authController.register(json);
        assertNotNull(response);
    }

    @Test
    void testAuthController_Register_WithEmptyFields() {
        RegisterDTO dto = new RegisterDTO("", "", "", "", "", null);
        String json = Json.toJson(dto);
        String response = authController.register(json);
        assertNotNull(response);
        assertTrue(response.contains("Ungueltige Eingaben"));
    }

    @Test
    void testAuthController_Logout_WithValidDTO() {
        LoginDTO dto = new LoginDTO("testUser", null);
        String json = Json.toJson(dto);
        String response = authController.logout(json);
        assertNotNull(response);
    }

    @Test
    void testAuthController_ActivateAccount_WithValidToken() {
        String response = authController.activateAccount("token:validToken");
        assertNotNull(response);
    }

    @Test
    void testAuthController_ActivateAccount_WithInvalidToken() {
        String response = authController.activateAccount("invalid");
        assertNotNull(response);
        assertTrue(response.contains("Ungueltiger Token"));
    }

    // ============================================================
    // ChatController
    // ============================================================

    @Test
    void testChatController_SendMessage_WithValidMessage() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello World", java.time.LocalDateTime.now(), "room1"
        );
        String json = Json.toJson(msg);
        String response = chatController.sendMessage(json);
        assertNotNull(response);
    }

    @Test
    void testChatController_SendMessage_WithNullSender() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            null, "Hello", java.time.LocalDateTime.now(), "room1"
        );
        String json = Json.toJson(msg);
        String response = chatController.sendMessage(json);
        assertNotNull(response);
    }

    @Test
    void testChatController_GetLastMessage_WithValidRoom() {
        // Envoyer un message
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "testRoom"
        );
        chatController.sendMessage(Json.toJson(msg));
        
        String response = chatController.getLastMessage("testRoom");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetLastMessage_WithEmptyRoom() {
        String response = chatController.getLastMessage("inexistant");
        assertNotNull(response);
        assertTrue(response.contains("Keine Nachrichten vorhanden"));
    }

    @Test
    void testChatController_GetAllMessages_WithValidRoom() {
        String response = chatController.getAllMessages("testRoom");
        assertNotNull(response);
    }

    @Test
    void testChatController_GetAllMessages_WithEmptyRoom() {
        String response = chatController.getAllMessages("inexistant");
        assertNotNull(response);
    }

    // ============================================================
    // SpielController
    // ============================================================

    @Test
    void testSpielController_WaehleKarte_WithValidDTO() {
        KartenWahlDTO dto = new KartenWahlDTO("TestRaum", "Spieler1", 0, "Maki", 1, 1);
        String json = Json.toJson(dto);
        String response = spielController.waehleKarte(json);
        assertNotNull(response);
    }

    @Test
    void testSpielController_ContinueSpiel_WithValidRequest() {
        String json = "{\"raumName\":\"TestRaum\"}";
        String response = spielController.continueSpiel(json);
        assertNotNull(response);
    }

    @Test
    void testSpielController_BeendeSpiel_WithValidRequest() {
        String json = "{\"raumName\":\"TestRaum\"}";
        String response = spielController.beendeSpiel(json);
        assertNotNull(response);
    }

    @Test
    void testSpielController_IsSessionActive_WithValidRoom() {
        assertFalse(spielController.isSessionActive("TestRaum"));
    }

    @Test
    void testSpielController_GetSession_WithValidRoom() {
        assertNull(spielController.getSession("TestRaum"));
    }

    @Test
    void testSpielController_FuehreBotZuegeAus_WithValidRoom() {
        int result = spielController.fuehreBotZuegeAus("TestRaum");
        assertEquals(0, result);
    }
}
