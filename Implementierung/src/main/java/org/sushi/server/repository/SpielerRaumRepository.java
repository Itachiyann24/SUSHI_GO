package org.sushi.server.repository;

import org.sushi.shared.model.Spielraum;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SpielerRaumRepository {
    private final Connection connection;

    public SpielerRaumRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Speichert einen Spieler in einem Raum.
     *
     * @param spielerId Die ID des Spielers
     * @param raumId Die ID des Raums
     * @throws SQLException Bei Datenbankfehlern
     */
    public void save(String spielerId, String raumId) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("""
            INSERT INTO SPIELERRAUM (spielerId, raumId)
            VALUES (?, ?)
        """);
        stmt.setString(1, spielerId);
        stmt.setString(2, raumId);
        stmt.executeUpdate();
    }

    /**
     * Löscht einen Spieler aus einem Raum.
     *
     * @param spielerId Die ID des Spielers
     * @throws SQLException Bei Datenbankfehlern
     */
    public void deleteUser(String spielerId) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("""
            DELETE FROM SPIELERRAUM WHERE spielerId = ?
        """);
        stmt.setString(1, spielerId);
        stmt.executeUpdate();
    }

    /**
     * Löscht alle Spieler aus einem Raum (löscht den Raum).
     *
     * @param raumId Die ID des Raums
     * @throws SQLException Bei Datenbankfehlern
     */
    public void deleteByRoom(String raumId) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("""
            DELETE FROM SPIELERRAUM WHERE raumId = ?
        """);
        stmt.setString(1, raumId);
        stmt.executeUpdate();
    }

    /**
     * Gibt alle Mitglieder eines Raums zurück.
     *
     * @param raumId Die ID des Raums
     * @return Liste der Spieler-IDs
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<String> getAllMembersId(String raumId) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("""
            SELECT spielerId FROM SPIELERRAUM WHERE raumId = ?
        """);
        stmt.setString(1, raumId);
        ResultSet rs = stmt.executeQuery();

        List<String> list = new ArrayList<>();
        while (rs.next()) {
            list.add(rs.getString("spielerId"));
        }
        return list;
    }
    /**
     * Aktualisiert einen existierenden Spielraum.
     *
     * @param spielraum Der zu aktualisierende Spielraum
     * @throws SQLException Bei Datenbankfehlern
     */
    public void update(Spielraum spielraum) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("""
            UPDATE Spielraum 
            SET name = ?, maxSpieler = ?, ISTPRIVAT = ?, passwort = ?, 
                hostId = ?, status = ?, timerEinstellung = ?
            WHERE raumId = ?
        """);
        stmt.setString(1, spielraum.getName());
        stmt.setInt(2, spielraum.getMaxSpieler());
        stmt.setBoolean(3, spielraum.isPrivat());
        stmt.setString(4, spielraum.getPassWort());
        stmt.setString(5, spielraum.getHostId());
        stmt.setString(6, spielraum.getStatus().toString());
        stmt.setInt(7, spielraum.getTimerEinstellung());
        stmt.setString(8, spielraum.getRaumId());

        stmt.executeUpdate();
    }
}