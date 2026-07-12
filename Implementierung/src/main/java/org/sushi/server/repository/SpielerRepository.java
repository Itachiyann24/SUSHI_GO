package org.sushi.server.repository;

import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.shared.model.Spieler;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository zur Persistierung und Abfrage von {@link Spieler}-Objekten über JDBC.
 *
 * @author SEP Gruppe 06
 * @version 3.0 - Mit update-Methode für Statistiken
 */
public class SpielerRepository {

    private final Connection connection;

    public SpielerRepository(Connection connection) {
        this.connection = connection;
    }

    // ============================================================
    // ABFRAGEMETHODEN
    // ============================================================

    public Spieler findById(String id) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE id = ?");
        stmt.setString(1, id);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return createSpielerFromResultSet(rs);
    }

    public Spieler findByUserName(String name) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE benutzername = ?");
        stmt.setString(1, name);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return createSpielerFromResultSet(rs);
    }

    public Spieler findByToken(String token) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE token = ?");
        stmt.setString(1, token);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return createSpielerFromResultSet(rs);
    }

    public boolean exists(String name) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE benutzername = ?");
        stmt.setString(1, name);
        ResultSet rs = stmt.executeQuery();
        return rs.next();
    }

    // ============================================================
    // BESTENLISTE
    // ============================================================

    public List<Spieler> getBestSpieler() throws SQLException {
        List<Spieler> bestSpieler = new ArrayList<>();
        PreparedStatement stmt = connection.prepareStatement("""
            SELECT * FROM Spieler
            ORDER BY anzahlGewonneneSpiele DESC
        """);
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            bestSpieler.add(createSpielerFromResultSet(rs));
        }
        return bestSpieler;
    }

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
    // PERSISTIERUNG
    // ============================================================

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
        smt.setString(12, spieler.getAvatarPath());
        smt.executeUpdate();
    }

    public void delete(Spieler spieler) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("DELETE FROM Spieler WHERE id = ?");
        stmt.setString(1, spieler.getId());
        stmt.executeUpdate();
    }

    // ============================================================
    //  NEU: UPDATE - STATISTIKEN SPEICHERN
    // ============================================================

    public void update(Spieler spieler) throws SQLException {
        PreparedStatement smt = connection.prepareStatement("""
            UPDATE Spieler SET 
                benutzername = ?,
                vorName = ?,
                nachName = ?,
                passwortHash = ?,
                email = ?,
                status = ?,
                anzahlGewonneneSpiele = ?,
                anzahlGespielteSpiele = ?,
                token = ?,
                activationTokenExpiresAt = ?,
                AVATAR_PATH = ?
            WHERE id = ?
        """);
        smt.setString(1, spieler.getBenutzername());
        smt.setString(2, spieler.getVorName());
        smt.setString(3, spieler.getNachName());
        smt.setString(4, spieler.getPasswortHash());
        smt.setString(5, spieler.getEmail());
        smt.setString(6, spieler.getStatus().toString());
        smt.setInt(7, spieler.getAnzahlGewonneneSpiel());
        smt.setInt(8, spieler.getAnzahlGespielteSpiele());
        smt.setString(9, spieler.getToken());
        smt.setTimestamp(10, Timestamp.valueOf(spieler.getActivationTokenExpiresAt()));
        smt.setString(11, spieler.getAvatarPath());
        smt.setString(12, spieler.getId());

        int rows = smt.executeUpdate();
        if (rows > 0) {
            System.out.println("Spieler " + spieler.getBenutzername() + " aktualisiert");
        } else {
            System.err.println("️ Spieler " + spieler.getBenutzername() + " nicht gefunden für Update");
        }
    }

    // ============================================================
    // HILFSMETHODEN
    // ============================================================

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