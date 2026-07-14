package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.*;
import org.sushi.shared.model.*;
import org.sushi.shared.dto.RegisterDTO;
import java.sql.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ServiceAdditionalTest {

    private Connection connection;
    private SpielerRepository spielerRepository;
    private SpielraumRepository spielraumRepository;
    private SpielerRaumRepository spielerRaumRepository;
    private AuthService authService;
    private LobbyService lobbyService;
    private ChatService chatService;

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
        chatService = new ChatService(new ChatRepository());
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) connection.close();
    }

    // ============================================================
    // AuthService - Tests supplémentaires
    // ============================================================

    @Test
    void testAuthService_Register_WithMaxUsername() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "ABCDEFGHIJKLMNOPQRST", "password123", null);
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("ABCDEFGHIJKLMNOPQRST", result.getBenutzername());
    }

    @Test
    void testAuthService_Register_WithMinUsername() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "ABC", "password123", null);
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("ABC", result.getBenutzername());
    }

    @Test
    void testAuthService_Register_WithLongPassword() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123456789", null);
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("TestUser", result.getBenutzername());
    }

    // ============================================================
    // ChatService - Tests supplémentaires
    // ============================================================

    @Test
    void testChatService_SendMessage_WithLongText() {
        String longText = "A".repeat(1000);
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", longText, LocalDateTime.now(), "room1"
        );
        chatService.sendMessage(msg);
        var last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals(longText, last.getText());
    }

    @Test
    void testChatService_SendMessage_WithSpecialCharacters() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello! @#$%^&*()", LocalDateTime.now(), "room1"
        );
        chatService.sendMessage(msg);
        var last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Hello! @#$%^&*()", last.getText());
    }

    @Test
    void testChatService_SendMessage_WithUnicode() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello 世界 🌍", LocalDateTime.now(), "room1"
        );
        chatService.sendMessage(msg);
        var last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Hello 世界 🌍", last.getText());
    }

    // ============================================================
    // LobbyService - Tests supplémentaires
    // ============================================================

    @Test
    void testLobbyService_CreateRoom_WithMaxPlayers2() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 2, null, host, 30);
        assertNotNull(raum);
        assertEquals(2, raum.getMaxSpieler());
    }

    @Test
    void testLobbyService_CreateRoom_WithMaxPlayers5() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 5, null, host, 30);
        assertNotNull(raum);
        assertEquals(5, raum.getMaxSpieler());
    }

    @Test
    void testLobbyService_CreateRoom_WithTimer0() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 0);
        assertNotNull(raum);
        assertEquals(0, raum.getTimerEinstellung());
    }

    @Test
    void testLobbyService_CreateRoom_WithTimer60() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 60);
        assertNotNull(raum);
        assertEquals(60, raum.getTimerEinstellung());
    }

    @Test
    void testLobbyService_JoinRoom_WithMultiplePlayers() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);

        for (int i = 1; i <= 3; i++) {
            RegisterDTO playerDto = new RegisterDTO("Player" + i, "P", "player" + i + "@test.com", "PlayerUser" + i, "password123", null);
            authService.register(playerDto);
            Spieler player = spielerRepository.findByUserName("PlayerUser" + i);
            boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), null);
            assertTrue(result);
        }

        var members = lobbyService.getMemberOfTheRoom(raum.getRaumId());
        assertNotNull(members);
        assertEquals(4, members.size());
    }

    @Test
    void testLobbyService_JoinRoom_PlayerAlreadyInRoom() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);

        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");

        lobbyService.beitreten(raum.getRaumId(), player.getId(), null);
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), null);
        assertTrue(result);
    }

    @Test
    void testLobbyService_GetSpielerByBenutzername_WithSpecialChars() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "Test_User-123", "password123", null);
        authService.register(dto);
        Spieler result = lobbyService.getSpielerByBenutzername("Test_User-123");
        assertNotNull(result);
        assertEquals("Test_User-123", result.getBenutzername());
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
}
