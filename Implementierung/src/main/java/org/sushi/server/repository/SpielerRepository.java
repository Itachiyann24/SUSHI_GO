package org.sushi.server.repository;

import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.shared.model.Spieler;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository zur Persistierung und Abfrage von {@link Spieler}-Objekten ueber JDBC.
 * <p>
 * Diese Klasse ist verantwortlich fuer alle Datenbankoperationen, die Spieler betreffen:
 * <ul>
 *   <li>Speichern neuer Spieler</li>
 *   <li>Abfragen von Spielern (nach ID, Benutzername, Token)</li>
 *   <li>Loeschen von Spielern</li>
 *   <li>Abfragen der Bestenliste</li>
 * </ul>
 * </p>
 *
 * @author Michel Ange Nji-Le
 * @version 2.0
 * @see Spieler
 * @see BestSpieler
 * @see java.sql.Connection
 */
public class SpielerRepository {

    /** Datenbankverbindung fuer JDBC-Operationen */
    private final Connection connection;

    /**
     * Konstruktor fuer das SpielerRepository.
     *
     * @param connection Die Datenbankverbindung
     */
    public SpielerRepository(Connection connection) {
        this.connection = connection;
    }

    // ============================================================
    // ABFRAGEMETHODEN
    // ============================================================

    /**
     * Sucht einen Spieler anhand seiner eindeutigen ID.
     *
     * @param id Die eindeutige ID des Spielers (UUID)
     * @return Der gefundene Spieler oder null, falls nicht vorhanden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler findById(String id) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE id = ?");
        stmt.setString(1, id);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return createSpielerFromResultSet(rs);
    }

    /**
     * Sucht einen Spieler anhand seines Benutzernamens.
     * <p>
     * Der Benutzername ist eindeutig in der Datenbank.
     * </p>
     *
     * @param name Der Benutzername des Spielers
     * @return Der gefundene Spieler oder null, falls nicht vorhanden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler findByUserName(String name) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE benutzername = ?");
        stmt.setString(1, name);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return createSpielerFromResultSet(rs);
    }

    /**
     * Sucht einen Spieler anhand seines Aktivierungstokens.
     * <p>
     * Wird fuer die Kontoaktivierung verwendet.
     * </p>
     *
     * @param token Der Aktivierungstoken
     * @return Der gefundene Spieler oder null, falls nicht vorhanden
     * @throws SQLException Bei Datenbankfehlern
     */
    public Spieler findByToken(String token) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE token = ?");
        stmt.setString(1, token);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return createSpielerFromResultSet(rs);
    }

    /**
     * Prueft, ob ein Benutzername bereits in der Datenbank existiert.
     *
     * @param name Der zu pruefende Benutzername
     * @return true, wenn der Benutzername bereits vergeben ist
     * @throws SQLException Bei Datenbankfehlern
     */
    public boolean exists(String name) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE benutzername = ?");
        stmt.setString(1, name);
        ResultSet rs = stmt.executeQuery();
        return rs.next();
    }

    // ============================================================
    // BESTENLISTE
    // ============================================================

    /**
     * Gibt alle Spieler sortiert nach Anzahl der gewonnenen Spiele zurueck.
     * <p>
     * Wird fuer die Bestenliste verwendet.
     * </p>
     *
     * @return Liste aller Spieler, sortiert nach Siegen (absteigend)
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<Spieler> getBestSpieler() throws SQLException {
        List<Spieler> bestSpieler = new ArrayList<>();
        PreparedStatement stmt = connection.prepareStatement("""
            SELECT * FROM Spieler
            ORDER BY ANZAHLGEWONNENESPIELE DESC
        """);
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            bestSpieler.add(createSpielerFromResultSet(rs));
        }
        return bestSpieler;
    }

    /**
     * Gibt die Top 10 Spieler (nach Anzahl der gewonnenen Spiele) zurueck.
     * <p>
     * Wird fuer die Anzeige der Bestenliste in der Lobby verwendet.
     * </p>
     *
     * @return Liste der besten 10 Spieler als DTOs
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<BestSpieler> getTop10Spieler() throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("""
            SELECT benutzername, anzahlGewonneneSpiele
            FROM Spieler
            ORDER BY anzahlGewonneneSpiele DESC
            LIMIT 10
        """);
        ResultSet rs = stmt.executeQuery();
        List<BestSpieler> top10 = new ArrayList<>();
        while (rs.next()) {
            top10.add(new BestSpieler(rs.getString("benutzername"), rs.getInt("anzahlGewonneneSpiele")));
        }
        return top10;
    }

    // ============================================================
    // PERSISTIERUNGSMETHODEN
    // ============================================================

    /**
     * Speichert einen neuen Spieler in der Datenbank.
     * <p>
     * Der Avatar-Pfad wird zusammen mit allen anderen Daten gespeichert.
     * </p>
     *
     * @param spieler Der zu speichernde Spieler
     * @throws SQLException Bei Datenbankfehlern
     */
    public void save(Spieler spieler) throws SQLException {
        PreparedStatement smt = connection.prepareStatement("""
            INSERT INTO Spieler (benutzername, vorName, nachName, passwortHash, email, status,
                                 anzahlGewonneneSpiele, anzahlGespielteSpiele, id, token,
                                 activationTokenExpiresAt, AVATAR_PATH)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """);
        smt.setString(1, spieler.getBenutzername());
        smt.setString(2, spieler.getVorName());
        smt.setString(3, spieler.getNachName());
        smt.setString(4, spieler.getPasswortHash());
        smt.setString(5, spieler.getEmail());
        smt.setString(6, spieler.getStatus().toString());
        smt.setInt(7, spieler.getAnzahlGewonneneSpiel());
        smt.setInt(8, spieler.getAnzahlGespielteSpiele());
        smt.setString(9, spieler.getId());
        smt.setString(10, spieler.getToken());
        smt.setTimestamp(11, Timestamp.valueOf(spieler.getActivationTokenExpiresAt()));
        smt.setString(12, spieler.getAvatarPath());  // Avatar-Pfad speichern
        smt.executeUpdate();
    }

    /**
     * Loescht einen Spieler aus der Datenbank.
     *
     * @param spieler Der zu loeschende Spieler
     * @throws SQLException Bei Datenbankfehlern
     */
    public void delete(Spieler spieler) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("DELETE FROM Spieler WHERE id = ?");
        stmt.setString(1, spieler.getId());
        stmt.executeUpdate();
    }

    // ============================================================
    // HILFSMETHODEN
    // ============================================================

    /**
     * Hilfsmethode zum Erstellen eines Spieler-Objekts aus einem ResultSet.
     * <p>
     * Liest alle Felder aus der Datenbank, einschliesslich des Avatar-Pfads.
     * Wird von allen Abfragemethoden verwendet.
     * </p>
     *
     * @param rs Das ResultSet mit den Spielerdaten
     * @return Der erstellte Spieler mit allen Daten
     * @throws SQLException Bei Datenbankfehlern
     */
    private Spieler createSpielerFromResultSet(ResultSet rs) throws SQLException {
        return new Spieler.AllDataBuilder()
                .id(rs.getString("id"))
                .benutzername(rs.getString("benutzername"))
                .vorName(rs.getString("vorName"))
                .nachName(rs.getString("nachName"))
                .passwortHash(rs.getString("passwortHash"))
                .email(rs.getString("email"))
                .status(SpielerStatus.valueOf(rs.getString("status")))
                .anzahlGewonneneSpiel(rs.getInt("anzahlGewonneneSpiele"))
                .anzahlGespielteSpiele(rs.getInt("anzahlGespielteSpiele"))
                .token(rs.getString("token"))
                .activationTokenExpiresAt(rs.getTimestamp("activationTokenExpiresAt").toLocalDateTime())
                .avatarPath(rs.getString("AVATAR_PATH"))
                .build();
    }
}