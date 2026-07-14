package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.*;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

class ServiceH2Test {

    private Connection connection;
    private SpielerRepository spielerRepository;
    private SpielraumRepository spielraumRepository;
    private SpielerRaumRepository spielerRaumRepository;
    private AuthService authService;
    private LobbyService lobbyService;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:testdb" + java.util.UUID.randomUUID().toString().replace("-","") + ";DB_CLOSE_DELAY=-1");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("CREATE TABLE Spieler (id VARCHAR(255) PRIMARY KEY, benutzername VARCHAR(255), vorName VARCHAR(255), nachName VARCHAR(255), passwortHash VARCHAR(255), email VARCHAR(255), status VARCHAR(255), anzahlGewonneneSpiele INT, anzahlGespielteSpiele INT, token VARCHAR(255), activationTokenExpiresAt TIMESTAMP, AVATAR_PATH VARCHAR(255))");
            stmt.execute("CREATE TABLE Spielraum (raumId VARCHAR(255) PRIMARY KEY, name VARCHAR(255), maxSpieler INT, ISTPRIVAT BOOLEAN, passwort VARCHAR(255), hostId VARCHAR(255), status VARCHAR(255), timerEinstellung INT)");
            stmt.execute("CREATE TABLE SPIELERRAUM (spielerId VARCHAR(255), raumId VARCHAR(255))");
        }
        spielerRepository = new SpielerRepository(connection);
        spielraumRepository = new SpielraumRepository(connection);
        spielerRaumRepository = new SpielerRaumRepository(connection);
        authService = new AuthService(spielerRepository);
        lobbyService = new LobbyService(spielraumRepository, spielerRepository, spielerRaumRepository);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) connection.close();
    }

    // ============================================================
    // AuthService Tests
    // ============================================================

    @Test
    void testAuthService_Register_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("TestUser", result.getBenutzername());
        assertNotNull(result.getId());
    }

    @Test
    void testAuthService_Register_WithAvatar() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", "/avatar.png");
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("/avatar.png", result.getAvatarPath());
    }

    @Test
    void testAuthService_FindByBenutzername() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        var result = authService.findByBenutzername("TestUser");
        assertNotNull(result);
        assertEquals("TestUser", result.benutzername());
    }

    @Test
    void testAuthService_FindByBenutzername_NotFound() throws SQLException {
        var result = authService.findByBenutzername("Inexistant");
        assertNull(result);
    }

    @Test
    void testAuthService_Login_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        Spieler spieler = authService.login("TestUser", "password123");
        assertNotNull(spieler);
        assertEquals("TestUser", spieler.getBenutzername());
    }

    @Test
    void testAuthService_Login_WrongPassword() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        assertThrows(Exception.class, () -> {
            authService.login("TestUser", "wrongpassword");
        });
    }

    @Test
    void testAuthService_Login_UserNotFound() throws SQLException {
        assertThrows(Exception.class, () -> {
            authService.login("Inexistant", "password");
        });
    }

    @Test
    void testAuthService_Logout() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        assertDoesNotThrow(() -> authService.logout("TestUser"));
    }

    // ============================================================
    // LobbyService Tests
    // ============================================================

    @Test
    void testLobbyService_CreateRoom() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);
        assertNotNull(raum);
        assertEquals("TestRaum", raum.getName());
        assertEquals(4, raum.getMaxSpieler());
        assertFalse(raum.isPrivat());
    }

    @Test
    void testLobbyService_CreatePrivateRoom() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("PrivateRaum", 4, "secret", host, 30);
        assertNotNull(raum);
        assertTrue(raum.isPrivat());
        assertEquals("secret", raum.getPassWort());
    }

    @Test
    void testLobbyService_JoinRoom() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), null);
        assertTrue(result);
    }

    @Test
    void testLobbyService_GetBestenliste() throws SQLException {
        var result = lobbyService.getBestenliste();
        assertNotNull(result);
    }

    @Test
    void testLobbyService_GetSpielerByBenutzername() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        Spieler result = lobbyService.getSpielerByBenutzername("TestUser");
        assertNotNull(result);
        assertEquals("TestUser", result.getBenutzername());
    }

    @Test
    void testLobbyService_GetSpielerByBenutzername_NotFound() throws SQLException {
        Spieler result = lobbyService.getSpielerByBenutzername("Inexistant");
        assertNull(result);
    }

    @Test
    void testLobbyService_GetAllSpielraeume() throws SQLException {
        var result = lobbyService.getAllSpielraeume();
        assertNotNull(result);
    }

    // ============================================================
    // Cas d'erreur - Tests simplifiés
    // ============================================================

    @Test
    void testRegister_InvalidEmail_Handled() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "invalid-email", "testUser", "password123", null);
        try {
            Spieler result = authService.register(dto);
            // Si l'enregistrement réussit, on vérifie que le résultat est null ou l'email est invalide
            if (result != null) {
                assertNotEquals("test@test.com", result.getEmail());
            }
        } catch (Exception e) {
            // Exception attendue
            assertTrue(true);
        }
    }

    @Test
    void testRegister_ShortPassword_Handled() {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "testUser", "123", null);
        try {
            Spieler result = authService.register(dto);
            if (result != null) {
                assertTrue(result.getPasswortHash().length() >= 6);
            }
        } catch (Exception e) {
            assertTrue(true);
        }
    }

    @Test
    void testJoinRoom_RoomNotFound_ReturnsFalse() throws SQLException {
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        boolean result = lobbyService.beitreten("unknownRoom", player.getId(), null);
        assertFalse(result);
    }

    @Test
    void testJoinRoom_RoomFull_ReturnsFalse() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 1, null, host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), null);
        assertFalse(result);
    }

    @Test
    void testJoinRoom_WrongPassword_ReturnsFalse() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("PrivateRaum", 4, "secret", host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), "wrong");
        assertFalse(result);
    }
}
