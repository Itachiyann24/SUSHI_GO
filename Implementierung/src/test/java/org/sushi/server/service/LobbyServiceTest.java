package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.*;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.model.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

class LobbyServiceTest {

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

    @Test
    void testGetSpielService_ReturnsNotNull() {
        assertNotNull(lobbyService.getSpielService());
    }

    @Test
    void testCreateRoom_Valid_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRoom", 4, null, host, 30);
        assertNotNull(raum);
        assertEquals("TestRoom", raum.getName());
        assertEquals(4, raum.getMaxSpieler());
        assertFalse(raum.isPrivat());
    }

    @Test
    void testCreatePrivateRoom_Valid_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("PrivateRoom", 4, "secret", host, 30);
        assertNotNull(raum);
        assertTrue(raum.isPrivat());
        assertEquals("secret", raum.getPassWort());
    }

    @Test
    void testCreateRoom_MaxPlayers2_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("Room2", 2, null, host, 30);
        assertNotNull(raum);
        assertEquals(2, raum.getMaxSpieler());
    }

    @Test
    void testCreateRoom_MaxPlayers5_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("Room5", 5, null, host, 30);
        assertNotNull(raum);
        assertEquals(5, raum.getMaxSpieler());
    }

    @Test
    void testCreateRoom_Timer0_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("Timer0", 4, null, host, 0);
        assertNotNull(raum);
        assertEquals(0, raum.getTimerEinstellung());
    }

    @Test
    void testCreateRoom_Timer60_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("Timer60", 4, null, host, 60);
        assertNotNull(raum);
        assertEquals(60, raum.getTimerEinstellung());
    }

    @Test
    void testJoinRoom_Valid_Success() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("JoinRoom", 4, null, host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), null);
        assertTrue(result);
    }

    @Test
    void testJoinRoom_WithPassword_Success() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("PassRoom", 4, "secret", host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), "secret");
        assertTrue(result);
    }

    @Test
    void testJoinRoom_WrongPassword_ReturnsFalse() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("PrivateRoom", 4, "secret", host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), "wrong");
        assertFalse(result);
    }

    @Test
    void testJoinRoom_RoomFull_ReturnsFalse() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("FullRoom", 1, null, host, 30);
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        boolean result = lobbyService.beitreten(raum.getRaumId(), player.getId(), null);
        assertFalse(result);
    }

    @Test
    void testJoinRoom_RoomNotFound_ReturnsFalse() throws SQLException {
        RegisterDTO playerDto = new RegisterDTO("Player", "P", "player@test.com", "PlayerUser", "password123", null);
        authService.register(playerDto);
        Spieler player = spielerRepository.findByUserName("PlayerUser");
        boolean result = lobbyService.beitreten("invalidRoom", player.getId(), null);
        assertFalse(result);
    }

    @Test
    void testGetAllSpielraeume_ReturnsList() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        lobbyService.erstelleSpielraum("Room1", 4, null, host, 30);
        var result = lobbyService.getAllSpielraeume();
        assertNotNull(result);
        assertTrue(result.size() >= 1);
    }

    @Test
    void testGetBestenliste_ReturnsList() throws SQLException {
        RegisterDTO dto1 = new RegisterDTO("Test1", "User1", "test1@test.com", "User1", "password123", null);
        RegisterDTO dto2 = new RegisterDTO("Test2", "User2", "test2@test.com", "User2", "password123", null);
        authService.register(dto1);
        authService.register(dto2);
        var result = lobbyService.getBestenliste();
        assertNotNull(result);
    }

    @Test
    void testGetSpielerByBenutzername_Valid_ReturnsSpieler() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        Spieler result = lobbyService.getSpielerByBenutzername("TestUser");
        assertNotNull(result);
        assertEquals("TestUser", result.getBenutzername());
    }

    @Test
    void testGetSpielerByBenutzername_Invalid_ReturnsNull() throws SQLException {
        Spieler result = lobbyService.getSpielerByBenutzername("NonExistent");
        assertNull(result);
    }

    @Test
    void testGetSpielerById_Valid_ReturnsSpieler() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "TestUser", "password123", null);
        authService.register(dto);
        Spieler spieler = spielerRepository.findByUserName("TestUser");
        var found = lobbyService.getSpielerById(spieler.getId());
        assertNotNull(found);
        assertEquals("TestUser", found.getBenutzername());
    }

    @Test
    void testGetSpielerById_Invalid_ReturnsNull() throws SQLException {
        var spieler = lobbyService.getSpielerById("invalidId");
        assertNull(spieler);
    }

    @Test
    void testGetSpielraumByName_Valid_ReturnsRaum() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        lobbyService.erstelleSpielraum("TestRoom", 4, null, host, 30);
        var raum = lobbyService.getSpielraumByName("TestRoom");
        assertNotNull(raum);
        assertEquals("TestRoom", raum.getName());
    }

    @Test
    void testGetSpielraumByName_Invalid_ReturnsNull() throws SQLException {
        var raum = lobbyService.getSpielraumByName("NonExistent");
        assertNull(raum);
    }

    @Test
    void testGetSpielraumById_Valid_ReturnsRaum() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(dto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("TestRoom", 4, null, host, 30);
        var found = lobbyService.getSpielraumById(raum.getRaumId());
        assertNotNull(found);
        assertEquals("TestRoom", found.getName());
    }

    @Test
    void testGetSpielraumById_Invalid_ReturnsNull() throws SQLException {
        var raum = lobbyService.getSpielraumById("invalidId");
        assertNull(raum);
    }

    @Test
    void testGetMemberOfTheRoom_Valid_ReturnsList() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("MemberRoom", 4, null, host, 30);
        var members = lobbyService.getMemberOfTheRoom(raum.getRaumId());
        assertNotNull(members);
    }

    @Test
    void testGetMemberOfTheRoom_Invalid_ReturnsEmptyList() throws SQLException {
        var members = lobbyService.getMemberOfTheRoom("invalidRoom");
        assertNotNull(members);
        assertTrue(members.isEmpty());
    }

    @Test
    void testSaveSpielerStats_Valid_Success() throws SQLException {
        RegisterDTO dto = new RegisterDTO("Test", "User", "test@test.com", "SaveUser", "password123", null);
        authService.register(dto);
        Spieler spieler = spielerRepository.findByUserName("SaveUser");
        spieler.erhoeheGewonneneSpiele();
        spieler.erhoeheGespielteSpiele();
        assertDoesNotThrow(() -> lobbyService.saveSpielerStats(spieler));
    }

    @Test
    void testAddBot_Valid_Success() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("BotRoom", 4, null, host, 30);
        Spieler bot = lobbyService.addBot("BotRoom", "HostUser", "Einfach");
        assertNotNull(bot);
        assertTrue(bot.istBot());
    }

    @Test
    void testAddBot_Complex_Success() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("BotRoom", 4, null, host, 30);
        Spieler bot = lobbyService.addBot("BotRoom", "HostUser", "Komplex");
        assertNotNull(bot);
        assertTrue(bot.istBot());
        assertEquals("Komplex", bot.getNachName());
    }

    @Test
    void testAddBot_RoomFull_Throws() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("FullRoom", 1, null, host, 30);
        assertThrows(IllegalArgumentException.class, () -> lobbyService.addBot("FullRoom", "HostUser", "Einfach"));
    }

    @Test
    void testRemoveBot_Valid_Success() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        Spielraum raum = lobbyService.erstelleSpielraum("BotRoom", 4, null, host, 30);
        Spieler bot = lobbyService.addBot("BotRoom", "HostUser", "Einfach");
        boolean removed = lobbyService.removeBot("BotRoom", "HostUser", bot.getBenutzername());
        assertTrue(removed);
    }

    @Test
    void testRemoveBot_NotHost_Throws() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        lobbyService.erstelleSpielraum("BotRoom", 4, null, host, 30);
        assertThrows(IllegalArgumentException.class, () -> lobbyService.removeBot("BotRoom", "NotHost", "Bot_1"));
    }

    @Test
    void testRemoveBot_BotNotFound_Throws() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        lobbyService.erstelleSpielraum("BotRoom", 4, null, host, 30);
        assertThrows(IllegalArgumentException.class, () -> lobbyService.removeBot("BotRoom", "HostUser", "NonExistentBot"));
    }

    @Test
    void testDeleteRoom_Valid_Success() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        lobbyService.erstelleSpielraum("DeleteRoom", 4, null, host, 30);
        boolean deleted = lobbyService.loescheSpielraum("DeleteRoom", "HostUser");
        assertTrue(deleted);
    }

    @Test
    void testDeleteRoom_NotHost_Throws() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        lobbyService.erstelleSpielraum("DeleteRoom", 4, null, host, 30);
        assertThrows(IllegalArgumentException.class, () -> lobbyService.loescheSpielraum("DeleteRoom", "NotHost"));
    }

    @Test
    void testDeleteRoom_RoomNotFound_Throws() throws SQLException {
        assertThrows(IllegalArgumentException.class, () -> lobbyService.loescheSpielraum("NonExistent", "HostUser"));
    }

    @Test
    void testStarteSpiel_NotEnoughPlayers_Throws() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        lobbyService.erstelleSpielraum("StartRoom", 4, null, host, 30);
        assertThrows(IllegalArgumentException.class, () -> lobbyService.starteSpiel("StartRoom", "HostUser"));
    }

    @Test
    void testStarteSpiel_RoomNotFound_Throws() throws SQLException {
        assertThrows(IllegalArgumentException.class, () -> lobbyService.starteSpiel("NonExistent", "HostUser"));
    }

    @Test
    void testStarteSpiel_NotHost_Throws() throws SQLException {
        RegisterDTO hostDto = new RegisterDTO("Host", "H", "host@test.com", "HostUser", "password123", null);
        authService.register(hostDto);
        Spieler host = spielerRepository.findByUserName("HostUser");
        lobbyService.erstelleSpielraum("StartRoom", 4, null, host, 30);
        assertThrows(IllegalArgumentException.class, () -> lobbyService.starteSpiel("StartRoom", "NotHost"));
    }
}
