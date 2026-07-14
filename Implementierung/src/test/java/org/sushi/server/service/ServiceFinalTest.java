package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.*;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.model.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

class ServiceFinalTest {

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
            stmt.execute("CREATE TABLE Spieler (id VARCHAR(255) PRIMARY KEY, benutzername VARCHAR(255) UNIQUE, vorName VARCHAR(255), nachName VARCHAR(255), passwortHash VARCHAR(255), email VARCHAR(255), status VARCHAR(255), anzahlGewonneneSpiele INT, anzahlGespielteSpiele INT, token VARCHAR(255), activationTokenExpiresAt TIMESTAMP, AVATAR_PATH VARCHAR(255))");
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
    // AuthService - Tests
    // ============================================================

    @Test
    void testAuthService_Register_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", "/avatar.png");
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("TestUser", result.getBenutzername());
    }

    @Test
    void testAuthService_Login_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUserLogin", "password123", null);
        authService.register(dto);
        Spieler result = authService.login("TestUserLogin", "password123");
        assertNotNull(result);
        assertEquals("TestUserLogin", result.getBenutzername());
    }

    @Test
    void testAuthService_Login_WrongPassword_Throws() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUserLogin2", "password123", null);
        authService.register(dto);
        assertThrows(Exception.class, () -> authService.login("TestUserLogin2", "wrong"));
    }

    @Test
    void testAuthService_Logout_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUserLogout", "password123", null);
        authService.register(dto);
        assertDoesNotThrow(() -> authService.logout("TestUserLogout"));
    }

    // ============================================================
    // LobbyService - Tests
    // ============================================================

    @Test
    void testLobbyService_CreateRoom_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRoom", 4, null, host, 30);
        assertNotNull(raum);
        assertEquals("TestRoom", raum.getName());
    }

    @Test
    void testLobbyService_JoinRoom_Valid() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUserJoin", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUserJoin");
        Spielraum raum = lobbyService.erstelleSpielraum("JoinRoom", 4, null, host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUserJoin", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUserJoin");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), null);
        assertTrue(result);
    }

    @Test
    void testLobbyService_JoinRoom_WrongPassword() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUserWrong", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUserWrong");
        Spielraum raum = lobbyService.erstelleSpielraum("PrivateJoin", 4, "secret", host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUserWrong", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUserWrong");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), "wrong");
        assertFalse(result);
    }

    @Test
    void testLobbyService_GetBestenliste() throws SQLException {
        var result = lobbyService.getBestenliste();
        assertNotNull(result);
    }

    @Test
    void testLobbyService_GetAllSpielraeume() throws SQLException {
        var result = lobbyService.getAllSpielraeume();
        assertNotNull(result);
    }

    @Test
    void testLobbyService_GetSpielerByBenutzername_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "GetUser", "password123", null);
        authService.register(dto);
        Spieler result = lobbyService.getSpielerByBenutzername("GetUser");
        assertNotNull(result);
        assertEquals("GetUser", result.getBenutzername());
    }

    @Test
    void testLobbyService_GetSpielerByBenutzername_Invalid() throws SQLException {
        Spieler result = lobbyService.getSpielerByBenutzername("NonExistent");
        assertNull(result);
    }

    @Test
    void testLobbyService_GetMemberOfTheRoom_Valid() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUserMember", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUserMember");
        Spielraum raum = lobbyService.erstelleSpielraum("MemberRoom", 4, null, host, 30);
        var members = lobbyService.getMemberOfTheRoom(raum.getRaumId());
        assertNotNull(members);
    }

    @Test
    void testLobbyService_GetMemberOfTheRoom_Invalid() throws SQLException {
        var members = lobbyService.getMemberOfTheRoom("invalidRoom");
        assertNotNull(members);
        assertTrue(members.isEmpty());
    }
}
