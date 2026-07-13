package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.*;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

class ServiceFinalPushTest {

    private Connection connection;
    private SpielerRepository spielerRepository;
    private SpielraumRepository spielraumRepository;
    private SpielerRaumRepository spielerRaumRepository;
    private AuthService authService;
    private LobbyService lobbyService;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:testdb" + System.currentTimeMillis() + ";DB_CLOSE_DELAY=-1");
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE Spieler (
                    id VARCHAR(255) PRIMARY KEY,
                    benutzername VARCHAR(255),
                    vorName VARCHAR(255),
                    nachName VARCHAR(255),
                    passwortHash VARCHAR(255),
                    email VARCHAR(255),
                    status VARCHAR(255),
                    anzahlGewonneneSpiele INT,
                    anzahlGespielteSpiele INT,
                    token VARCHAR(255),
                    activationTokenExpiresAt TIMESTAMP,
                    AVATAR_PATH VARCHAR(255)
                )
            """);
            stmt.execute("""
                CREATE TABLE Spielraum (
                    raumId VARCHAR(255) PRIMARY KEY,
                    name VARCHAR(255),
                    maxSpieler INT,
                    ISTPRIVAT BOOLEAN,
                    passwort VARCHAR(255),
                    hostId VARCHAR(255),
                    status VARCHAR(255),
                    timerEinstellung INT
                )
            """);
            stmt.execute("""
                CREATE TABLE SPIELERRAUM (
                    spielerId VARCHAR(255),
                    raumId VARCHAR(255)
                )
            """);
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
    // LobbyService - Tests supplémentaires
    // ============================================================

    @Test
    void testLobbyService_ErstelleSpielraum_WithTimer() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 60);
        assertNotNull(raum);
        assertEquals(60, raum.getTimerEinstellung());
    }

    @Test
    void testLobbyService_ErstelleSpielraum_DuplicateName_Throws() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        
        lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);
        assertThrows(IllegalArgumentException.class, () -> {
            lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);
        });
    }

    @Test
    void testLobbyService_JoinRoom_WithPassword() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("PrivateRaum", 4, "secret", host, 30);
        
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), "secret");
        assertTrue(result);
    }

    @Test
    void testLobbyService_JoinRoom_WrongPassword_ReturnsFalse() throws SQLException {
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

    @Test
    void testLobbyService_JoinRoom_RoomFull_ReturnsFalse() throws SQLException {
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
    void testLobbyService_GetMemberOfTheRoom() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);
        
        var members = lobbyService.getMemberOfTheRoom(raum.getRaumId());
        assertNotNull(members);
    }

    @Test
    void testLobbyService_GetMemberOfTheRoom_NotFound() throws SQLException {
        var members = lobbyService.getMemberOfTheRoom("inexistant");
        assertNotNull(members);
        assertTrue(members.isEmpty());
    }

    @Test
    void testLobbyService_GetSpielraumByName() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);
        
        var raum = lobbyService.getSpielraumByName("TestRaum");
        assertNotNull(raum);
        assertEquals("TestRaum", raum.getName());
    }

    @Test
    void testLobbyService_GetSpielraumByName_NotFound() throws SQLException {
        var raum = lobbyService.getSpielraumByName("Inexistant");
        assertNull(raum);
    }

    @Test
    void testLobbyService_GetSpielraumById() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);
        
        var found = lobbyService.getSpielraumById(raum.getRaumId());
        assertNotNull(found);
        assertEquals("TestRaum", found.getName());
    }

    @Test
    void testLobbyService_GetSpielraumById_NotFound() throws SQLException {
        var raum = lobbyService.getSpielraumById("inexistant");
        assertNull(raum);
    }

    @Test
    void testLobbyService_GetSpielerById() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        Spieler spieler = spielerRepository.findByUserName("TestUser");
        
        var found = lobbyService.getSpielerById(spieler.getId());
        assertNotNull(found);
        assertEquals("TestUser", found.getBenutzername());
    }

    @Test
    void testLobbyService_GetSpielerById_NotFound() throws SQLException {
        var spieler = lobbyService.getSpielerById("inexistant");
        assertNull(spieler);
    }

    @Test
    void testLobbyService_SaveSpielerStats() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        Spieler spieler = spielerRepository.findByUserName("TestUser");
        spieler.erhoeheGewonneneSpiele();
        
        assertDoesNotThrow(() -> lobbyService.saveSpielerStats(spieler));
    }
}
