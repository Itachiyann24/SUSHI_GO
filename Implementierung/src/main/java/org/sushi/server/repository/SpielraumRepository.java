package org.sushi.server.repository;

import org.sushi.shared.enums.StatusRaum;
import org.sushi.shared.model.Spielraum;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository fuer Spielraum-Datenbankzugriffe.
 * <p>
 * Diese Klasse verwaltet die Persistenz von Spielraeumen in der Datenbank.
 * Sie bietet Methoden zum Speichern, Abrufen, Aktualisieren und Loeschen
 * von Spielraeumen.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see Spielraum
 * @see StatusRaum
 * @see java.sql.Connection
 */
public class SpielraumRepository {

    private final Connection connection;

    /**
     * Konstruktor fuer das SpielraumRepository.
     *
     * @param connection Die Datenbankverbindung
     */
    public SpielraumRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Gibt alle Spielraeume aus der Datenbank zurueck.
     *
     * @return Liste aller Spielraeume
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<Spielraum> getAllSpielraeume() throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spielraum");
        ResultSet rs = stmt.executeQuery();
        List<Spielraum> spielraumList = new ArrayList<>();

        while (rs.next()) {
            Spielraum spielraum = new Spielraum(
                    rs.getString("raumId"),
                    rs.getString("name"),
                    rs.getString("passwort"),
                    rs.getInt("maxSpieler"),
                    rs.getBoolean("ISTPRIVAT"),
                    StatusRaum.valueOf(rs.getString("status")),
                    rs.getInt("timerEinstellung"),
                    rs.getString("hostId")
            );
            spielraumList.add(spielraum);
        }
        return spielraumList;
    }

    /**
     * Loescht einen Spielraum aus der Datenbank.
     *
     * @param spielraum Der zu loeschende Spielraum
     * @throws SQLException Bei Datenbankfehlern
     */
    public void delete(Spielraum spielraum) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("DELETE FROM Spielraum WHERE raumId = ?");
        stmt.setString(1, spielraum.getRaumId());
        stmt.executeUpdate();
    }

    /**
     * Speichert einen neuen Spielraum in der Datenbank.
     *
     * @param spielraum Der zu speichernde Spielraum
     * @throws SQLException Bei Datenbankfehlern
     */
    public void save(Spielraum spielraum) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("""
            INSERT INTO Spielraum (raumId, name, maxSpieler, ISTPRIVAT, passwort, hostId, status, timerEinstellung)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """);
        stmt.setString(1, spielraum.getRaumId());
        stmt.setString(2, spielraum.getName());
        stmt.setInt(3, spielraum.getMaxSpieler());
        stmt.setBoolean(4, spielraum.isPrivat());
        stmt.setString(5, spielraum.getPassWort());
        stmt.setString(6, spielraum.getHostId());
        stmt.setString(7, spielraum.getStatus().toString());
        stmt.setInt(8, spielraum.getTimerEinstellung());

        stmt.executeUpdate();
    }

    /**
     * Findet einen Spielraum anhand seiner ID.
     *
     * @param id Die Raum-ID
     * @return Spielraum oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spielraum findById(String id) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spielraum WHERE raumId = ?");
        stmt.setString(1, id);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) {
            return null;
        }
        return new Spielraum(
                rs.getString("raumId"),
                rs.getString("name"),
                rs.getString("passwort"),
                rs.getInt("maxSpieler"),
                rs.getBoolean("ISTPRIVAT"),
                StatusRaum.valueOf(rs.getString("status")),
                rs.getInt("timerEinstellung"),
                rs.getString("hostId")
        );
    }

    /**
     * Findet einen Spielraum anhand seines Namens.
     *
     * @param name Der Raumname
     * @return Spielraum oder null, falls nicht gefunden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spielraum findByName(String name) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spielraum WHERE name = ?");
        stmt.setString(1, name);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) {
            return null;
        }
        return new Spielraum(
                rs.getString("raumId"),
                rs.getString("name"),
                rs.getString("passwort"),
                rs.getInt("maxSpieler"),
                rs.getBoolean("ISTPRIVAT"),
                StatusRaum.valueOf(rs.getString("status")),
                rs.getInt("timerEinstellung"),
                rs.getString("hostId")
        );
    }

    /**
     * Aktualisiert einen existierenden Spielraum in der Datenbank.
     *
     * @param spielraum Der zu aktualisierende Spielraum (muss bereits existieren)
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

    /**
     * Setzt den Status eines Raums auf "LAUFEND".
     * <p>
     * Diese Methode wird verwendet, wenn ein Spiel in einem Raum gestartet wird.
     * </p>
     *
     * @param raumId Die ID des Raums
     * @throws SQLException Bei Datenbankfehlern
     */
    public void setStatusOfLaufend(String raumId) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement(
                """
                UPDATE Spielraum
                SET Status = 'LAUFEND'
                WHERE raumId = ? 
                """
        );

        stmt.setString(1, raumId);
        stmt.executeUpdate();
    }
}