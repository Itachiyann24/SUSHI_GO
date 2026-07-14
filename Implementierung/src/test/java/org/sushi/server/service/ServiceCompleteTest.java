package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.*;
import org.sushi.shared.model.*;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.LoginDTO;
import java.sql.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ServiceCompleteTest {

    private Connection connection;
    private SpielerRepository spielerRepository;
    private SpielraumRepository spielraumRepository;
    private SpielerRaumRepository spielerRaumRepository;
    private AuthService authService;
    private LobbyService lobbyService;
    private ChatService chatService;
    private BestSpielerService bestSpielerService;
    private SpielService spielService;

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
        bestSpielerService = new BestSpielerService(spielerRepository);
        spielService = new SpielService();
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) connection.close();
    }

    // ============================================================
    // AuthService - Tests
    // ============================================================

    @Test
    void testAuthService_Register_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", "/avatar.png");
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("TestUser", result.getBenutzername());
        assertEquals("/avatar.png", result.getAvatarPath());
    }

    @Test
    void testAuthService_Login_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        Spieler result = authService.login("TestUser", "password123");
        assertNotNull(result);
        assertEquals("TestUser", result.getBenutzername());
    }

    @Test
    void testAuthService_Login_WrongPassword_Throws() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        assertThrows(Exception.class, () -> authService.login("TestUser", "wrongpassword"));
    }

    @Test
    void testAuthService_Login_UserNotFound_Throws() throws SQLException {
        assertThrows(Exception.class, () -> authService.login("Inexistant", "password"));
    }

    @Test
    void testAuthService_Logout_WithUser() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        assertDoesNotThrow(() -> authService.logout("TestUser"));
    }

    @Test
    void testAuthService_Logout_WithoutUser() {
        assertDoesNotThrow(() -> authService.logout("Inexistant"));
    }

    @Test
    void testAuthService_FindByBenutzername_Existing() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        var result = authService.findByBenutzername("TestUser");
        assertNotNull(result);
        assertEquals("TestUser", result.benutzername());
    }

    @Test
    void testAuthService_FindByBenutzername_NonExisting() throws SQLException {
        var result = authService.findByBenutzername("Inexistant");
        assertNull(result);
    }

    // ============================================================
    // ChatService - Tests
    // ============================================================

    @Test
    void testChatService_SendAndGet() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", LocalDateTime.now(), "room1"
        );
        chatService.sendMessage(msg);
        var last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Hello", last.getText());
        assertEquals("Sender", last.getSender());
    }

    @Test
    void testChatService_SendMultipleMessages() {
        org.sushi.shared.messages.Message msg1 = new org.sushi.shared.messages.Message(
            "Sender1", "First", LocalDateTime.now(), "room1"
        );
        org.sushi.shared.messages.Message msg2 = new org.sushi.shared.messages.Message(
            "Sender2", "Second", LocalDateTime.now(), "room1"
        );
        chatService.sendMessage(msg1);
        chatService.sendMessage(msg2);
        var all = chatService.getAllMessages("room1");
        assertEquals(2, all.size());
        assertEquals("First", all.get(0).getText());
        assertEquals("Second", all.get(1).getText());
    }

    @Test
    void testChatService_DifferentRooms() {
        org.sushi.shared.messages.Message msg1 = new org.sushi.shared.messages.Message(
            "Sender1", "Hello", LocalDateTime.now(), "room1"
        );
        org.sushi.shared.messages.Message msg2 = new org.sushi.shared.messages.Message(
            "Sender2", "World", LocalDateTime.now(), "room2"
        );
        chatService.sendMessage(msg1);
        chatService.sendMessage(msg2);
        assertEquals(1, chatService.getAllMessages("room1").size());
        assertEquals(1, chatService.getAllMessages("room2").size());
    }

    @Test
    void testChatService_EmptyRoom() {
        var last = chatService.getLastMessage("inexistant");
        assertNull(last);
        var all = chatService.getAllMessages("inexistant");
        assertNotNull(all);
        assertTrue(all.isEmpty());
    }

    // ============================================================
    // LobbyService - Tests
    // ============================================================

    @Test
    void testLobbyService_CreateRoom_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);
        assertNotNull(raum);
        assertEquals("TestRaum", raum.getName());
        assertEquals(4, raum.getMaxSpieler());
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
    void testLobbyService_JoinRoom_Success() throws SQLException {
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
    void testLobbyService_JoinRoom_WrongPassword() throws SQLException {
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
    void testLobbyService_JoinRoom_RoomFull() throws SQLException {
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
    void testLobbyService_JoinRoom_RoomNotFound() throws SQLException {
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        boolean result = lobbyService.beitreten("inexistant", player.getId(), null);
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
    void testLobbyService_GetMemberOfTheRoom() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRaum", 4, null, host, 30);
        var members = lobbyService.getMemberOfTheRoom(raum.getRaumId());
        assertNotNull(members);
    }

    // ============================================================
    // BestSpielerService - Tests
    // ============================================================

    @Test
    void testBestSpielerService_Constructor() {
        assertNotNull(bestSpielerService);
    }

    // ============================================================
    // SpielService - Tests
    // ============================================================

    @Test
    void testSpielService_Constructor() {
        assertNotNull(spielService);
        assertNotNull(spielService.getAktiveSessions());
        assertNotNull(spielService.getAktiveSpiele());
    }

    @Test
    void testSpielService_CreateSession() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        SpielSession session = spielService.createSession(raum);
        assertNotNull(session);
        assertEquals("TestRaum", session.getRaumName());
    }

    @Test
    void testSpielService_GetSessionByName() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        SpielSession session = spielService.getSessionByName("TestRaum");
        assertNotNull(session);
        assertEquals("TestRaum", session.getRaumName());
    }

    @Test
    void testSpielService_GetSessionByName_NotFound() {
        SpielSession session = spielService.getSessionByName("Inexistant");
        assertNull(session);
    }

    @Test
    void testSpielService_IsSessionActive() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        assertTrue(spielService.isSessionActive("TestRaum"));
        assertFalse(spielService.isSessionActive("Inexistant"));
    }

    @Test
    void testSpielService_ForceStopGame() {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        boolean result = spielService.forceStopGame("TestRaum");
        assertTrue(result);
        assertFalse(spielService.isSessionActive("TestRaum"));
    }

    @Test
    void testSpielService_ForceStopGame_NotFound() {
        boolean result = spielService.forceStopGame("Inexistant");
        assertFalse(result);
    }
}
