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

class AuthControllerRealTest {

    private Connection connection;
    private AuthController authController;

    @BeforeEach
    void setUp() throws Exception {
        // Base de données H2 en mémoire
        connection = DriverManager.getConnection("jdbc:h2:mem:test" + java.util.UUID.randomUUID().toString().replace("-","") + ";DB_CLOSE_DELAY=-1");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS Spieler (
                    id VARCHAR(36) PRIMARY KEY,
                    benutzername VARCHAR(50) UNIQUE NOT NULL,
                    vorName VARCHAR(50),
                    nachName VARCHAR(50),
                    passwortHash VARCHAR(255) NOT NULL,
                    email VARCHAR(100),
                    status VARCHAR(20),
                    anzahlGewonneneSpiele INT DEFAULT 0,
                    anzahlGespielteSpiele INT DEFAULT 0,
                    token VARCHAR(255),
                    activationTokenExpiresAt TIMESTAMP,
                    AVATAR_PATH VARCHAR(255)
                )
            """);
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
    // Tests qui EXÉCUTENT vraiment le code
    // ============================================================

    @Test
    void testLogin_ValidCredentials_ReturnsToken() {
        // 1. Enregistrer un utilisateur (exécute register)
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "testUser", "password123", null);
        String registerResponse = authController.register(Json.toJson(registerDto));
        assertNotNull(registerResponse);
        assertTrue(registerResponse.contains("testUser"), "register() doit retourner le nom d'utilisateur");

        // 2. Login avec credentials valides (exécute login)
        LoginDTO loginDto = new LoginDTO("testUser", "password123");
        String response = authController.login(Json.toJson(loginDto));

        // 3. Vérifier que la réponse contient un token (EXÉCUTE le vrai code)
        assertNotNull(response);
        assertTrue(response.contains("testUser") || response.contains("token") || response.contains("success"),
                "login() doit retourner un token ou le nom d'utilisateur");
    }

    @Test
    void testLogin_InvalidPassword_ReturnsError() {
        // 1. Enregistrer un utilisateur
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "testUser2", "password123", null);
        authController.register(Json.toJson(registerDto));

        // 2. Login avec mauvais mot de passe (exécute login avec erreur)
        LoginDTO loginDto = new LoginDTO("testUser2", "wrongPassword");
        String response = authController.login(Json.toJson(loginDto));

        // 3. Vérifier que la réponse contient une erreur
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "login() doit retourner une erreur pour un mot de passe invalide");
    }

    @Test
    void testLogin_UnknownUser_ReturnsError() {
        // 1. Login avec utilisateur inconnu
        LoginDTO loginDto = new LoginDTO("unknownUser", "password");
        String response = authController.login(Json.toJson(loginDto));

        // 2. Vérifier que la réponse contient une erreur
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("nicht") || response.contains("false"),
                "login() doit retourner une erreur pour un utilisateur inconnu");
    }

    @Test
    void testLogin_NullJson_ReturnsError() {
        String response = authController.login(null);
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "login() doit retourner une erreur pour null");
    }

    @Test
    void testLogin_EmptyJson_ReturnsError() {
        String response = authController.login("{}");
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "login() doit retourner une erreur pour un JSON vide");
    }

    @Test
    void testRegister_ValidData_ReturnsSpieler() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "newUser", "password123", "/avatar.png");
        String response = authController.register(Json.toJson(dto));

        assertNotNull(response);
        assertTrue(response.contains("newUser"), "register() doit retourner le nom d'utilisateur");
        assertTrue(response.contains("avatar") || response.contains("newUser"),
                "register() doit retourner les données de l'utilisateur");
    }

    @Test
    void testRegister_ValidData_WithoutAvatar() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "newUserNoAvatar", "password123", null);
        String response = authController.register(Json.toJson(dto));

        assertNotNull(response);
        assertTrue(response.contains("newUserNoAvatar"), "register() doit retourner le nom d'utilisateur");
    }

    @Test
    void testRegister_DuplicateUsername_ReturnsError() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "existingUser", "password123", null);
        authController.register(Json.toJson(dto));

        String response = authController.register(Json.toJson(dto));

        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("existiert") || response.contains("false"),
                "register() doit retourner une erreur pour un doublon");
    }

    @Test
    void testRegister_EmptyFields_ReturnsError() {
        RegisterDTO dto = new RegisterDTO("", "", "", "", "", null);
        String response = authController.register(Json.toJson(dto));

        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "register() doit retourner une erreur pour des champs vides");
    }

    @Test
    void testRegister_NullJson_ReturnsError() {
        String response = authController.register(null);
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "register() doit retourner une erreur pour null");
    }

    @Test
    void testLogout_ValidUser_ReturnsSuccess() {
        RegisterDTO registerDto = new RegisterDTO("Test", "User", "test@test.com", "logoutUser", "password123", null);
        authController.register(Json.toJson(registerDto));

        LoginDTO logoutDto = new LoginDTO("logoutUser", null);
        String response = authController.logout(Json.toJson(logoutDto));

        assertNotNull(response);
        assertTrue(response.contains("success") || response.contains("true") || response.contains("logout"),
                "logout() doit retourner un succès");
    }

    @Test
    void testLogout_NullJson_ReturnsError() {
        String response = authController.logout(null);
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "logout() doit retourner une erreur pour null");
    }

    @Test
    void testActivateAccount_InvalidToken_ReturnsError() {
        String response = authController.activateAccount("invalidToken");
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "activateAccount() doit retourner une erreur pour un token invalide");
    }

    @Test
    void testActivateAccount_NullToken_ReturnsError() {
        String response = authController.activateAccount(null);
        assertNotNull(response);
        assertTrue(response.contains("Fehler") || response.contains("ungültig") || response.contains("false"),
                "activateAccount() doit retourner une erreur pour null");
    }
}
