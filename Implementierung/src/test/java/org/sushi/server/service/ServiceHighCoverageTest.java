package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.*;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ServiceHighCoverageTest {

    private Connection connection;
    private SpielerRepository spielerRepository;
    private SpielraumRepository spielraumRepository;
    private SpielerRaumRepository spielerRaumRepository;
    private AuthService authService;
    private LobbyService lobbyService;
    private ChatService chatService;
    private SpielService spielService;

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
        spielService = new SpielService();
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) connection.close();
    }

    // ============================================================
    // AuthService - Tests complets
    // ============================================================

    @Test
    void testAuthService_Register_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", "/avatar.png");
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("TestUser", result.getBenutzername());
        assertEquals("/avatar.png", result.getAvatarPath());
    }

    @Test
    void testAuthService_Register_WithoutAvatar() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUserNoAvatar", "password123", null);
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertNull(result.getAvatarPath());
    }

    @Test
    void testAuthService_Register_MinUsername() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "ABC", "password123", null);
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("ABC", result.getBenutzername());
    }

    @Test
    void testAuthService_Register_MaxUsername() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "ABCDEFGHIJKLMNOPQRST", "password123", null);
        Spieler result = authService.register(dto);
        assertNotNull(result);
        assertEquals("ABCDEFGHIJKLMNOPQRST", result.getBenutzername());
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
    void testAuthService_Login_UserNotFound_Throws() throws SQLException {
        assertThrows(Exception.class, () -> authService.login("NonExistent", "password"));
    }

    @Test
    void testAuthService_Logout_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUserLogout", "password123", null);
        authService.register(dto);
        assertDoesNotThrow(() -> authService.logout("TestUserLogout"));
    }

    @Test
    void testAuthService_Logout_NonExistent() {
        assertDoesNotThrow(() -> authService.logout("NonExistent"));
    }

    @Test
    void testAuthService_FindByBenutzername_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "FindUser", "password123", null);
        authService.register(dto);
        var result = authService.findByBenutzername("FindUser");
        assertNotNull(result);
        assertEquals("FindUser", result.benutzername());
    }

    @Test
    void testAuthService_FindByBenutzername_Invalid() throws SQLException {
        var result = authService.findByBenutzername("NonExistent");
        assertNull(result);
    }

    @Test
    void testAuthService_ToDto_Valid() {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        map.put("benutzername", "testUser");
        map.put("passwort", "password123");
        var dto = authService.toDto(map);
        assertNotNull(dto);
        assertEquals("testUser", dto.benutzerName());
    }

    @Test
    void testAuthService_ToDto_Empty() {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        var dto = authService.toDto(map);
        assertNotNull(dto);
        assertNull(dto.benutzerName());
    }

    // ============================================================
    // ChatService - Tests complets
    // ============================================================

    @Test
    void testChatService_SendMessage_Valid() {
        org.sushi.shared.messages.Message msg = new org.sushi.shared.messages.Message(
            "Sender", "Hello World!", LocalDateTime.now(), "room1"
        );
        chatService.sendMessage(msg);
        var last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Hello World!", last.getText());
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
    }

    @Test
    void testChatService_GetLastMessage_EmptyRoom() {
        var result = chatService.getLastMessage("emptyRoom");
        assertNull(result);
    }

    @Test
    void testChatService_GetAllMessages_EmptyRoom() {
        var result = chatService.getAllMessages("emptyRoom");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testChatService_GetLastMessage_Null() {
        var result = chatService.getLastMessage(null);
        assertNull(result);
    }

    @Test
    void testChatService_GetAllMessages_Null() {
        var result = chatService.getAllMessages(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ============================================================
    // LobbyService - Tests complets
    // ============================================================

    @Test
    void testLobbyService_CreateRoom_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRoom", 4, null, host, 30);
        assertNotNull(raum);
        assertEquals("TestRoom", raum.getName());
        assertEquals(4, raum.getMaxSpieler());
    }

    @Test
    void testLobbyService_CreatePrivateRoom() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser2", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser2");
        Spielraum raum = lobbyService.erstelleSpielraum("PrivateRoom", 4, "secret", host, 30);
        assertNotNull(raum);
        assertTrue(raum.isPrivat());
        assertEquals("secret", raum.getPassWort());
    }

    @Test
    void testLobbyService_CreateRoom_MaxPlayers2() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser3", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser3");
        Spielraum raum = lobbyService.erstelleSpielraum("Room2", 2, null, host, 30);
        assertNotNull(raum);
        assertEquals(2, raum.getMaxSpieler());
    }

    @Test
    void testLobbyService_CreateRoom_MaxPlayers5() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser4", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser4");
        Spielraum raum = lobbyService.erstelleSpielraum("Room5", 5, null, host, 30);
        assertNotNull(raum);
        assertEquals(5, raum.getMaxSpieler());
    }

    @Test
    void testLobbyService_CreateRoom_Timer0() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser5", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser5");
        Spielraum raum = lobbyService.erstelleSpielraum("RoomTimer0", 4, null, host, 0);
        assertNotNull(raum);
        assertEquals(0, raum.getTimerEinstellung());
    }

    @Test
    void testLobbyService_CreateRoom_Timer60() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser6", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser6");
        Spielraum raum = lobbyService.erstelleSpielraum("RoomTimer60", 4, null, host, 60);
        assertNotNull(raum);
        assertEquals(60, raum.getTimerEinstellung());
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
    void testLobbyService_JoinRoom_WithPassword() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUserPass", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUserPass");
        Spielraum raum = lobbyService.erstelleSpielraum("PassRoom", 4, "secret", host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUserPass", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUserPass");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), "secret");
        assertTrue(result);
    }

    @Test
    void testLobbyService_JoinRoom_WrongPassword() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUserWrong", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUserWrong");
        Spielraum raum = lobbyService.erstelleSpielraum("WrongRoom", 4, "secret", host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUserWrong", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUserWrong");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), "wrong");
        assertFalse(result);
    }

    @Test
    void testLobbyService_JoinRoom_RoomFull() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUserFull", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUserFull");
        Spielraum raum = lobbyService.erstelleSpielraum("FullRoom", 1, null, host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUserFull", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUserFull");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), null);
        assertFalse(result);
    }

    @Test
    void testLobbyService_JoinRoom_RoomNotFound() throws SQLException {
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUserNotFound", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUserNotFound");
        boolean result = lobbyService.beitreten("NonExistent", player.getId(), null);
        assertFalse(result);
    }

    @Test
    void testLobbyService_GetBestenliste() throws SQLException {
        RegisterDTO dto1 = new RegisterDTO("Test1", "User1", "test1@test.com", "User1", "password123", null);
        RegisterDTO dto2 = new RegisterDTO("Test2", "User2", "test2@test.com", "User2", "password123", null);
        authService.register(dto1);
        authService.register(dto2);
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
    void testLobbyService_GetSpielerById_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "GetUserById", "password123", null);
        authService.register(dto);
        Spieler spieler = spielerRepository.findByUserName("GetUserById");
        var found = lobbyService.getSpielerById(spieler.getId());
        assertNotNull(found);
        assertEquals("GetUserById", found.getBenutzername());
    }

    @Test
    void testLobbyService_GetSpielerById_Invalid() throws SQLException {
        var spieler = lobbyService.getSpielerById("invalidId");
        assertNull(spieler);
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

    @Test
    void testLobbyService_GetSpielraumByName_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUserName", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUserName");
        lobbyService.erstelleSpielraum("TestRoomName", 4, null, host, 30);
        var raum = lobbyService.getSpielraumByName("TestRoomName");
        assertNotNull(raum);
        assertEquals("TestRoomName", raum.getName());
    }

    @Test
    void testLobbyService_GetSpielraumByName_Invalid() throws SQLException {
        var raum = lobbyService.getSpielraumByName("NonExistent");
        assertNull(raum);
    }

    @Test
    void testLobbyService_GetSpielraumById_Valid() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUserById", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUserById");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRoomById", 4, null, host, 30);
        var found = lobbyService.getSpielraumById(raum.getRaumId());
        assertNotNull(found);
        assertEquals("TestRoomById", found.getName());
    }

    @Test
    void testLobbyService_GetSpielraumById_Invalid() throws SQLException {
        var raum = lobbyService.getSpielraumById("invalidId");
        assertNull(raum);
    }

    @Test
    void testLobbyService_SaveSpielerStats() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "SaveUser", "password123", null);
        authService.register(dto);
        Spieler spieler = spielerRepository.findByUserName("SaveUser");
        spieler.erhoeheGewonneneSpiele();
        spieler.erhoeheGespielteSpiele();
        assertDoesNotThrow(() -> lobbyService.saveSpielerStats(spieler));
    }

    // ============================================================
    // SpielService - Tests
    // ============================================================

    @Test
    void testSpielService_CreateSession_Valid() {
        Spielraum raum = new Spielraum("SpielTest", "pass", 4, 30, "hostId");
        SpielSession session = spielService.createSession(raum);
        assertNotNull(session);
        assertEquals("SpielTest", session.getRaumName());
    }

    @Test
    void testSpielService_GetSessionByName_Valid() {
        Spielraum raum = new Spielraum("SpielTest2", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        SpielSession session = spielService.getSessionByName("SpielTest2");
        assertNotNull(session);
        assertEquals("SpielTest2", session.getRaumName());
    }

    @Test
    void testSpielService_GetSessionByName_Invalid() {
        SpielSession session = spielService.getSessionByName("NonExistent");
        assertNull(session);
    }

    @Test
    void testSpielService_IsSessionActive_Valid() {
        Spielraum raum = new Spielraum("ActiveTest", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        assertTrue(spielService.isSessionActive("ActiveTest"));
    }

    @Test
    void testSpielService_IsSessionActive_Invalid() {
        assertFalse(spielService.isSessionActive("NonExistent"));
    }

    @Test
    void testSpielService_ForceStopGame_Valid() {
        Spielraum raum = new Spielraum("StopTest", "pass", 4, 30, "hostId");
        spielService.createSession(raum);
        boolean result = spielService.forceStopGame("StopTest");
        assertTrue(result);
        assertFalse(spielService.isSessionActive("StopTest"));
    }

    @Test
    void testSpielService_ForceStopGame_Invalid() {
        boolean result = spielService.forceStopGame("NonExistent");
        assertFalse(result);
    }

    @Test
    void testSpielService_GetAktiveSessions() {
        var sessions = spielService.getAktiveSessions();
        assertNotNull(sessions);
    }

    @Test
    void testSpielService_GetAktiveSpiele() {
        var spiele = spielService.getAktiveSpiele();
        assertNotNull(spiele);
    }
}
