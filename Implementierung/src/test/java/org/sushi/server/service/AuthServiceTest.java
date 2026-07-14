package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.model.Spieler;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private Connection connection;
    private SpielerRepository repository;
    private AuthService authService;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:testdb" + java.util.UUID.randomUUID().toString().replace("-","") + ";DB_CLOSE_DELAY=-1");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE TABLE Spieler (id VARCHAR(255) PRIMARY KEY, benutzername VARCHAR(255) UNIQUE, vorName VARCHAR(255), nachName VARCHAR(255), passwortHash VARCHAR(255), email VARCHAR(255), status VARCHAR(255), anzahlGewonneneSpiele INT, anzahlGespielteSpiele INT, token VARCHAR(255), activationTokenExpiresAt TIMESTAMP, AVATAR_PATH VARCHAR(255))");
        }
        repository = new SpielerRepository(connection);
        authService = new AuthService(repository);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) connection.close();
    }

    @Test
    void testRegister_ValidUser_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", "/avatar.png");
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("TestUser", result.getBenutzername());
        assertEquals("/avatar.png", result.getAvatarPath());
    }

    @Test
    void testRegister_WithoutAvatar_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUserNoAvatar", "password123", null);
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("TestUserNoAvatar", result.getBenutzername());
        assertNull(result.getAvatarPath());
    }

    @Test
    void testLogin_ValidCredentials_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        Spieler result = authService.login("TestUser", "password123");
        assertNotNull(result);
        assertEquals("TestUser", result.getBenutzername());
    }

    @Test
    void testLogin_InvalidPassword_Throws() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        assertThrows(Exception.class, () -> authService.login("TestUser", "wrong"));
    }

    @Test
    void testLogin_UserNotFound_Throws() throws SQLException {
        assertThrows(Exception.class, () -> authService.login("NonExistent", "password"));
    }

    @Test
    void testLogout_ValidUser_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        assertDoesNotThrow(() -> authService.logout("TestUser"));
    }

    @Test
    void testLogout_NonExistentUser_Success() {
        assertDoesNotThrow(() -> authService.logout("NonExistent"));
    }

    @Test
    void testFindByBenutzername_ExistingUser_ReturnsDTO() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        var result = authService.findByBenutzername("TestUser");
        assertNotNull(result);
        assertEquals("TestUser", result.benutzername());
    }

    @Test
    void testFindByBenutzername_NonExistingUser_ReturnsNull() throws SQLException {
        var result = authService.findByBenutzername("NonExistent");
        assertNull(result);
    }

    @Test
    void testActivateAccount_InvalidToken_Throws() throws SQLException {
        assertThrows(Exception.class, () -> authService.activateAccount("invalidToken"));
    }

    @Test
    void testToDto_ValidMap_ReturnsRegisterDTO() {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        map.put("benutzername", "testUser");
        map.put("passwort", "password123");
        map.put("vorName", "Test");
        map.put("nachName", "User");
        map.put("email", "test@test.com");
        RegisterDTO result = authService.toDto(map);
        assertNotNull(result);
        assertEquals("testUser", result.benutzerName());
        assertEquals("password123", result.passwort());
    }

    @Test
    void testToDto_EmptyMap_ReturnsRegisterDTOWithNulls() {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        RegisterDTO result = authService.toDto(map);
        assertNotNull(result);
        assertNull(result.benutzerName());
        assertNull(result.passwort());
    }
}
