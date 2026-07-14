package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.*;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.model.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

class ServiceFinalPushTest {

    private Connection connection;
    private SpielerRepository spielerRepository;
    private SpielraumRepository spielraumRepository;
    private SpielerRaumRepository spielerRaumRepository;
    private AuthService authService;
    private LobbyService lobbyService;
    private ChatService chatService;
    private BestSpielerService bestSpielerService;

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
        chatService = new ChatService(new ChatRepository());
        bestSpielerService = new BestSpielerService(spielerRepository);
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
    void testAuthService_Login_InvalidPassword_Throws() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUserLogin2", "password123", null);
        authService.register(dto);
        assertThrows(Exception.class, () -> authService.login("TestUserLogin2", "wrong"));
    }

    @Test
    void testAuthService_Login_UserNotFound_Throws() throws SQLException {
        assertThrows(Exception.class, () -> authService.login("NonExistent", "password"));
    }

    @Test
    void testAuthService_Logout_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUserLogout", "password123", null);
        authService.register(dto);
        assertDoesNotThrow(() -> authService.logout("TestUserLogout"));
    }

    // ============================================================
    // ChatService - Tests
    // ============================================================

    @Test
    void testChatService_SendAndGet() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        chatService.sendMessage(msg);
        var last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Hello", last.getText());
    }

    @Test
    void testChatService_GetAll() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello", java.time.LocalDateTime.now(), "room1"
        );
        chatService.sendMessage(msg);
        var all = chatService.getAllMessages("room1");
        assertEquals(1, all.size());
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
    void testLobbyService_CreateRoom() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRoom", 4, null, host, 30);
        assertNotNull(raum);
        assertEquals("TestRoom", raum.getName());
    }

    @Test
    void testLobbyService_JoinRoom() throws SQLException {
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
    void testLobbyService_GetSpielerByBenutzername() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "GetUser", "password123", null);
        authService.register(dto);
        Spieler result = lobbyService.getSpielerByBenutzername("GetUser");
        assertNotNull(result);
        assertEquals("GetUser", result.getBenutzername());
    }

    // ============================================================
    // BestSpielerService - Tests
    // ============================================================

    @Test
    void testBestSpielerService_Constructor() {
        assertNotNull(bestSpielerService);
    }
}
