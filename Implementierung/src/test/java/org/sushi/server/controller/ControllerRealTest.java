package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.service.AuthService;
import org.sushi.shared.dto.LoginDTO;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.util.Json;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class ControllerRealTest {

    private Connection connection;
    private AuthController authController;

    @BeforeEach
    void setUp() throws Exception {
        connection = DriverManager.getConnection("jdbc:h2:mem:test" + java.util.UUID.randomUUID().toString().replace("-","") + ";DB_CLOSE_DELAY=-1");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS Spieler (id VARCHAR(36) PRIMARY KEY, benutzername VARCHAR(50) UNIQUE NOT NULL, vorName VARCHAR(50), nachName VARCHAR(50), passwortHash VARCHAR(255) NOT NULL, email VARCHAR(100), status VARCHAR(20), anzahlGewonneneSpiele INT DEFAULT 0, anzahlGespielteSpiele INT DEFAULT 0, token VARCHAR(255), activationTokenExpiresAt TIMESTAMP, AVATAR_PATH VARCHAR(255))");
        }
        SpielerRepository repo = new SpielerRepository(connection);
        AuthService service = new AuthService(repo);
        authController = new AuthController(service);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (connection != null) connection.close();
    }

    // ============================================================
    // Tests réels avec vérification du contenu
    // ============================================================

    @Test
    void testLogin_ValidCredentials_ReturnsToken() {
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "testUser", "password123", null);
        String registerResponse = authController.register(Json.toJson(registerDto));
        assertNotNull(registerResponse);
        assertTrue(registerResponse.contains("testUser") || registerResponse.contains("success"));

        LoginDTO loginDto = new LoginDTO("testUser", "password123");
        String response = authController.login(Json.toJson(loginDto));

        assertNotNull(response);
        assertTrue(response.contains("testUser") || response.contains("token") || response.contains("success"),
                "La réponse devrait contenir le nom d'utilisateur ou un token");
    }

    @Test
    void testLogin_InvalidPassword_ReturnsError() {
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "testUser2", "password123", null);
        authController.register(Json.toJson(registerDto));

        LoginDTO loginDto = new LoginDTO("testUser2", "wrongPassword");
        String response = authController.login(Json.toJson(loginDto));

        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testLogin_UnknownUser_ReturnsError() {
        LoginDTO loginDto = new LoginDTO("unknownUser", "password");
        String response = authController.login(Json.toJson(loginDto));

        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("nicht") || response.contains("false"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testLogin_NullJson_ReturnsError() {
        String response = authController.login(null);
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testLogin_EmptyJson_ReturnsError() {
        String response = authController.login("{}");
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testRegister_ValidData_ReturnsSpieler() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "newUser", "password123", "/avatar.png");
        String response = authController.register(Json.toJson(dto));

        assertNotNull(response);
        assertTrue(response.contains("newUser"), "La réponse devrait contenir le nom d'utilisateur");
        assertTrue(response.contains("avatar") || response.contains("newUser"),
                "La réponse devrait contenir les données de l'utilisateur");
    }

    @Test
    void testRegister_DuplicateUsername_ReturnsError() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "existingUser", "password123", null);
        authController.register(Json.toJson(dto));

        String response = authController.register(Json.toJson(dto));

        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("existiert") || response.contains("false"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testRegister_EmptyFields_ReturnsError() {
        RegisterDTO dto = new RegisterDTO("", "", "", "", "", null);
        String response = authController.register(Json.toJson(dto));

        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testRegister_NullJson_ReturnsError() {
        String response = authController.register(null);
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testLogout_ValidUser_ReturnsSuccess() {
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "logoutUser", "password123", null);
        authController.register(Json.toJson(registerDto));

        LoginDTO logoutDto = new LoginDTO("logoutUser", null);
        String response = authController.logout(Json.toJson(logoutDto));

        assertNotNull(response);
        assertTrue(response.contains("success") || response.contains("true") || response.contains("logout"),
                "La réponse devrait contenir un message de succès");
    }

    @Test
    void testLogout_NullJson_ReturnsError() {
        String response = authController.logout(null);
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testActivateAccount_InvalidToken_ReturnsError() {
        String response = authController.activateAccount("invalidToken");
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testActivateAccount_NullToken_ReturnsError() {
        String response = authController.activateAccount(null);
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "La réponse devrait contenir un message d'erreur");
    }
}
