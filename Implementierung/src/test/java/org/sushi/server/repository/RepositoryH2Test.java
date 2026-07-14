package org.sushi.server.repository;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spielraum;
import org.sushi.shared.enums.StatusRaum;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryH2Test {

    private Connection connection;
    private SpielerRepository spielerRepository;
    private SpielraumRepository spielraumRepository;
    private SpielerRaumRepository spielerRaumRepository;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:testdb" + java.util.UUID.randomUUID().toString().replace("-","") + ";DB_CLOSE_DELAY=-1");
        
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
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) connection.close();
    }

    // ============================================================
    // SpielerRepository Tests
    // ============================================================

    @Test
    void testSpielerRepository_Save() throws SQLException {
        Spieler spieler = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        spielerRepository.save(spieler);
        Spieler found = spielerRepository.findById(spieler.getId());
        assertNotNull(found);
        assertEquals("TestUser", found.getBenutzername());
    }

    @Test
    void testSpielerRepository_FindByUserName() throws SQLException {
        Spieler spieler = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        spielerRepository.save(spieler);
        Spieler found = spielerRepository.findByUserName("TestUser");
        assertNotNull(found);
        assertEquals("TestUser", found.getBenutzername());
    }

    @Test
    void testSpielerRepository_FindByUserName_NotFound() throws SQLException {
        Spieler found = spielerRepository.findByUserName("Inexistant");
        assertNull(found);
    }

    @Test
    void testSpielerRepository_Exists() throws SQLException {
        Spieler spieler = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        spielerRepository.save(spieler);
        assertTrue(spielerRepository.exists("TestUser"));
        assertFalse(spielerRepository.exists("Inexistant"));
    }

    @Test
    void testSpielerRepository_FindById_NotFound() throws SQLException {
        Spieler found = spielerRepository.findById("inexistant");
        assertNull(found);
    }

    @Test
    void testSpielerRepository_FindByToken() throws SQLException {
        Spieler spieler = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        String token = spieler.getToken();
        spielerRepository.save(spieler);
        Spieler found = spielerRepository.findByToken(token);
        assertNotNull(found);
        assertEquals("TestUser", found.getBenutzername());
    }

    @Test
    void testSpielerRepository_FindByToken_NotFound() throws SQLException {
        Spieler found = spielerRepository.findByToken("invalid");
        assertNull(found);
    }

    @Test
    void testSpielerRepository_Delete() throws SQLException {
        Spieler spieler = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        spielerRepository.save(spieler);
        spielerRepository.delete(spieler);
        Spieler found = spielerRepository.findById(spieler.getId());
        assertNull(found);
    }

    @Test
    void testSpielerRepository_GetBestSpieler() throws SQLException {
        Spieler s1 = new Spieler("User1", "U", "1", "hash123456", "u1@test.com");
        Spieler s2 = new Spieler("User2", "U", "2", "hash123456", "u2@test.com");
        s1.erhoeheGewonneneSpiele();
        s1.erhoeheGewonneneSpiele();
        s2.erhoeheGewonneneSpiele();
        spielerRepository.save(s1);
        spielerRepository.save(s2);
        var result = spielerRepository.getBestSpieler();
        assertNotNull(result);
        assertTrue(result.size() >= 2);
    }

    @Test
    void testSpielerRepository_GetTop10Spieler() throws SQLException {
        var result = spielerRepository.getTop10Spieler();
        assertNotNull(result);
    }

    @Test
    void testSpielerRepository_Update() throws SQLException {
        Spieler spieler = new Spieler("TestUser", "Test", "User", "hash123456", "test@test.com");
        spielerRepository.save(spieler);
        spieler.addPunkte(10);
        assertDoesNotThrow(() -> spielerRepository.update(spieler));
    }

    // ============================================================
    // SpielraumRepository Tests
    // ============================================================

    @Test
    void testSpielraumRepository_Save() throws SQLException {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielraumRepository.save(raum);
        Spielraum found = spielraumRepository.findById(raum.getRaumId());
        assertNotNull(found);
        assertEquals("TestRaum", found.getName());
    }

    @Test
    void testSpielraumRepository_FindByName() throws SQLException {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielraumRepository.save(raum);
        Spielraum found = spielraumRepository.findByName("TestRaum");
        assertNotNull(found);
        assertEquals("TestRaum", found.getName());
    }

    @Test
    void testSpielraumRepository_FindByName_NotFound() throws SQLException {
        Spielraum found = spielraumRepository.findByName("Inexistant");
        assertNull(found);
    }

    @Test
    void testSpielraumRepository_FindById_NotFound() throws SQLException {
        Spielraum found = spielraumRepository.findById("inexistant");
        assertNull(found);
    }

    @Test
    void testSpielraumRepository_GetAllSpielraeume() throws SQLException {
        Spielraum raum1 = new Spielraum("Raum1", "pass1", 4, 30, "hostId1");
        Spielraum raum2 = new Spielraum("Raum2", "pass2", 4, 30, "hostId2");
        spielraumRepository.save(raum1);
        spielraumRepository.save(raum2);
        var result = spielraumRepository.getAllSpielraeume();
        assertNotNull(result);
        assertTrue(result.size() >= 2);
    }

    @Test
    void testSpielraumRepository_Update() throws SQLException {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielraumRepository.save(raum);
        raum.setStatus(StatusRaum.LAUFEND);
        assertDoesNotThrow(() -> spielraumRepository.update(raum));
    }

    @Test
    void testSpielraumRepository_Delete() throws SQLException {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielraumRepository.save(raum);
        spielraumRepository.delete(raum);
        Spielraum found = spielraumRepository.findById(raum.getRaumId());
        assertNull(found);
    }

    @Test
    void testSpielraumRepository_SetStatusOfLaufend() throws SQLException {
        Spielraum raum = new Spielraum("TestRaum", "pass", 4, 30, "hostId");
        spielraumRepository.save(raum);
        assertDoesNotThrow(() -> spielraumRepository.setStatusOfLaufend(raum.getRaumId()));
    }

    // ============================================================
    // SpielerRaumRepository Tests
    // ============================================================

    @Test
    void testSpielerRaumRepository_Save() throws SQLException {
        spielerRaumRepository.save("spieler1", "raum1");
        var members = spielerRaumRepository.getAllMembersId("raum1");
        assertTrue(members.contains("spieler1"));
    }

    @Test
    void testSpielerRaumRepository_DeleteUser() throws SQLException {
        spielerRaumRepository.save("spieler1", "raum1");
        spielerRaumRepository.save("spieler2", "raum1");
        spielerRaumRepository.deleteUser("spieler1");
        var members = spielerRaumRepository.getAllMembersId("raum1");
        assertFalse(members.contains("spieler1"));
        assertTrue(members.contains("spieler2"));
    }

    @Test
    void testSpielerRaumRepository_DeleteByRoom() throws SQLException {
        spielerRaumRepository.save("spieler1", "raum1");
        spielerRaumRepository.save("spieler2", "raum1");
        spielerRaumRepository.deleteByRoom("raum1");
        var members = spielerRaumRepository.getAllMembersId("raum1");
        assertTrue(members.isEmpty());
    }

    @Test
    void testSpielerRaumRepository_GetAllMembersId_Empty() throws SQLException {
        var members = spielerRaumRepository.getAllMembersId("raum1");
        assertNotNull(members);
        assertTrue(members.isEmpty());
    }

    @Test
    void testSpielerRaumRepository_Update() throws SQLException {
        Spielraum raum = new Spielraum("raumId", "TestRaum", "pass", 4, false, StatusRaum.WARTEND, 30, "hostId");
        assertDoesNotThrow(() -> spielerRaumRepository.update(raum));
    }
}
