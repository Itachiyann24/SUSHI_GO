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
 * @author Michel Ange Nji-Le
 */
public class SpielerRepository {
    private final Connection connection;

    public SpielerRepository(Connection connection) {
        this.connection = connection;
    }

    public Spieler findById(String id) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE id = ?");
        stmt.setString(1, id);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return createSpielerFromResultSet(rs);
    }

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

    public Spieler findByUserName(String name) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE benutzername = ?");
        stmt.setString(1, name);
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

    public Spieler findByToken(String token) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("SELECT * FROM Spieler WHERE token = ?");
        stmt.setString(1, token);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return createSpielerFromResultSet(rs);
    }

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

    /**
     * Hilfsmethode zum Erstellen eines Spieler-Objekts aus einem ResultSet.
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
                .build();
    }
}