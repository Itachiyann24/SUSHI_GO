package org.sushi.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL = "jdbc:h2:~/sushigo;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";
    private static Connection connection;

    private Database() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            initTables();
        }
        return connection;
    }

    private static void initTables() throws SQLException {
        connection.createStatement().execute("""
            CREATE TABLE IF NOT EXISTS Spieler (
                id VARCHAR(36) PRIMARY KEY,
                benutzername VARCHAR(50) UNIQUE NOT NULL,
                vorName VARCHAR(50),
                nachName VARCHAR(50),
                passwortHash VARCHAR(255) NOT NULL,
                email VARCHAR(100),
                status VARCHAR(20),
                anzahlGewonneneSpiele INT DEFAULT 0,
                anzahlGespielteSpiele INT DEFAULT 0,
                token VARCHAR(255),
                activationTokenExpiresAt TIMESTAMP,
                AVATAR_PATH VARCHAR(255)
            )
        """);

        connection.createStatement().execute("""
            CREATE TABLE IF NOT EXISTS Spielraum (
                raumId VARCHAR(36) PRIMARY KEY,
                name VARCHAR(50) UNIQUE NOT NULL,
                maxSpieler INT NOT NULL,
                ISTPRIVAT BOOLEAN DEFAULT FALSE,
                passwort VARCHAR(50),
                hostId VARCHAR(36) NOT NULL,
                status VARCHAR(20) DEFAULT 'WARTEND',
                timerEinstellung INT DEFAULT 30
            )
        """);

        connection.createStatement().execute("""
            CREATE TABLE IF NOT EXISTS SPIELERRAUM (
                spielerId VARCHAR(36) NOT NULL,
                raumId VARCHAR(36) NOT NULL,
                PRIMARY KEY (spielerId, raumId),
                FOREIGN KEY (spielerId) REFERENCES Spieler(id) ON DELETE CASCADE,
                FOREIGN KEY (raumId) REFERENCES Spielraum(raumId) ON DELETE CASCADE
            )
        """);

        System.out.println("Datenbanktabellen initialisiert");
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Fehler beim Schliessen der Datenbank: " + e.getMessage());
        }
    }
}
