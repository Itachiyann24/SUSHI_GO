package org.sushi.server.repository;

import org.sushi.shared.model.Spielraum;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository fuer die Verwaltung der Beziehungen zwischen Spielern und Raeumen.
 * <p>
 * Diese Klasse ist verantwortlich fuer die Datenbankoperationen, die
 * die Zuordnung von Spielern zu Raeumen betreffen. Sie bietet Methoden
 * zum Speichern, Loeschen und Abrufen von Spieler-Raum-Zuordnungen.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see Spielraum
 * @see java.sql.Connection
 */
public class SpielerRaumRepository {

    private final Connection connection;

    /**
     * Konstruktor fuer das SpielerRaumRepository.
     *
     * @param connection Die Datenbankverbindung
     */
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
     * Loescht einen Spieler aus einem Raum.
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
     * Loescht alle Spieler aus einem Raum (loescht die Raum-Zuordnungen).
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
     * Gibt alle Mitglieder eines Raums zurueck.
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
     * <p>
     * Diese Methode aktualisiert die Raumdaten in der Datenbank, einschliesslich
     * Name, maximale Spielerzahl, Privatstatus, Passwort, Host, Status und Timer.
     * </p>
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