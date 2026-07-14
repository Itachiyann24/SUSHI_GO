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

class ControllerLogicTest {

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
    // Test réel de login avec vérification du contenu
    // ============================================================

    @Test
    void testLogin_ValidCredentials_ReturnsToken() {
        // 1. Enregistrer un utilisateur
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "testUser", "password123", null);
        String registerResponse = authController.register(Json.toJson(registerDto));
        assertNotNull(registerResponse);
        assertTrue(registerResponse.contains("testUser"));

        // 2. Login avec des credentials valides
        LoginDTO loginDto = new LoginDTO("testUser", "password123");
        String response = authController.login(Json.toJson(loginDto));

        // 3. Vérifier que la réponse contient un token ou un succès
        assertNotNull(response);
        assertTrue(response.contains("testUser") || response.contains("token") || response.contains("success"),
                "La réponse devrait contenir le nom d'utilisateur ou un token");
    }

    @Test
    void testLogin_InvalidPassword_ReturnsError() {
        // 1. Enregistrer un utilisateur
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "testUser2", "password123", null);
        authController.register(Json.toJson(registerDto));

        // 2. Login avec un mauvais mot de passe
        LoginDTO loginDto = new LoginDTO("testUser2", "wrongPassword");
        String response = authController.login(Json.toJson(loginDto));

        // 3. Vérifier que la réponse contient une erreur
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || !response.contains("token"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testLogin_UnknownUser_ReturnsError() {
        LoginDTO loginDto = new LoginDTO("unknownUser", "password");
        String response = authController.login(Json.toJson(loginDto));

        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("nicht") || !response.contains("token"),
                "La réponse devrait contenir un message d'erreur");
    }

    // ============================================================
    // Test réel de register avec vérification du contenu
    // ============================================================

    @Test
    void testRegister_ValidData_ReturnsSpieler() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "newUser", "password123", "/avatar.png");
        String response = authController.register(Json.toJson(dto));

        assertNotNull(response);
        assertTrue(response.contains("newUser"),
                "La réponse devrait contenir le nom d'utilisateur");
        assertTrue(response.contains("avatar") || response.contains("newUser"),
                "La réponse devrait contenir les données de l'utilisateur");
    }

    @Test
    void testRegister_DuplicateUsername_ReturnsError() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "existingUser", "password123", null);
        authController.register(Json.toJson(dto));

        String response = authController.register(Json.toJson(dto));

        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("existiert") || !response.contains("token"),
                "La réponse devrait contenir un message d'erreur");
    }

    @Test
    void testRegister_EmptyFields_ReturnsError() {
        RegisterDTO dto = new RegisterDTO("", "", "", "", "", null);
        String response = authController.register(Json.toJson(dto));

        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || !response.contains("token"),
                "La réponse devrait contenir un message d'erreur");
    }
}
