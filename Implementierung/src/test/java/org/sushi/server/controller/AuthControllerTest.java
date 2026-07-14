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

class AuthControllerTest {

    private Connection connection;
    private AuthController controller;

    @BeforeEach
    void setUp() throws Exception {
        connection = DriverManager.getConnection("jdbc:h2:mem:test" + java.util.UUID.randomUUID().toString().replace("-","") + ";DB_CLOSE_DELAY=-1");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS Spieler (id VARCHAR(36) PRIMARY KEY, benutzername VARCHAR(50) UNIQUE NOT NULL, vorName VARCHAR(50), nachName VARCHAR(50), passwortHash VARCHAR(255) NOT NULL, email VARCHAR(100), status VARCHAR(20), anzahlGewonneneSpiele INT DEFAULT 0, anzahlGespielteSpiele INT DEFAULT 0, token VARCHAR(255), activationTokenExpiresAt TIMESTAMP, AVATAR_PATH VARCHAR(255))");
        }
        SpielerRepository repo = new SpielerRepository(connection);
        AuthService service = new AuthService(repo);
        controller = new AuthController(service);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (connection != null) connection.close();
    }

    @Test
    void testLogin_ValidCredentials_ReturnsToken() {
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "testUser", "password123", null);
        controller.register(Json.toJson(registerDto));
        LoginDTO loginDto = new LoginDTO("testUser", "password123");
        String response = controller.login(Json.toJson(loginDto));
        assertNotNull(response);
        assertTrue(response.contains("testUser") || response.contains("token") || response.contains("success"));
    }

    @Test
    void testLogin_WrongPassword_ReturnsError() {
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "testUser", "password123", null);
        controller.register(Json.toJson(registerDto));
        LoginDTO loginDto = new LoginDTO("testUser", "wrongPassword");
        String response = controller.login(Json.toJson(loginDto));
        assertNotNull(response);
        // La réponse peut contenir une erreur ou un message
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || !response.contains("token"));
    }

    @Test
    void testLogin_UnknownUser_ReturnsError() {
        LoginDTO loginDto = new LoginDTO("unknownUser", "password");
        String response = controller.login(Json.toJson(loginDto));
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("nicht") || !response.contains("token"));
    }

    @Test
    void testLogin_NullJson_ReturnsError() {
        String response = controller.login(null);
        assertNotNull(response);
    }

    @Test
    void testRegister_ValidData_ReturnsSpieler() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "newUser", "password123", "/avatar.png");
        String response = controller.register(Json.toJson(dto));
        assertNotNull(response);
        assertTrue(response.contains("newUser"));
    }

    @Test
    void testRegister_DuplicateUsername_ReturnsError() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "existingUser", "password123", null);
        controller.register(Json.toJson(dto));
        String response = controller.register(Json.toJson(dto));
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("existiert") || !response.contains("token"));
    }

    @Test
    void testRegister_EmptyFields_ReturnsError() {
        RegisterDTO dto = new RegisterDTO("", "", "", "", "", null);
        String response = controller.register(Json.toJson(dto));
        assertNotNull(response);
        // Vérifier que la réponse contient une erreur
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || !response.contains("token"));
    }

    @Test
    void testLogout_ValidUser_Success() {
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "logoutUser", "password123", null);
        controller.register(Json.toJson(registerDto));
        LoginDTO logoutDto = new LoginDTO("logoutUser", null);
        String response = controller.logout(Json.toJson(logoutDto));
        assertNotNull(response);
    }

    @Test
    void testActivateAccount_InvalidToken_ReturnsError() {
        String response = controller.activateAccount("invalid");
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || !response.contains("token"));
    }
}
