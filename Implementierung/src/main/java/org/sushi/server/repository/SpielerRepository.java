package org.sushi.server.repository;

import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.shared.model.Spieler;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository zur Persistierung und Abfrage von {@link Spieler}-Objekten über JDBC.
 * <p>
 * Dieses Repository stellt CRUD-Operationen für die Spieler-Tabelle bereit.
 * Alle Methoden arbeiten direkt mit SQL über eine bestehende {@link Connection}.
 * Die Klasse übernimmt das Mapping zwischen Datenbankzeilen und der
 * Domänenklasse {@link Spieler}.
 * </p>
 * @author Michel Ange Nji-Le
 */

public class SpielerRepository {
    private final Connection connection;
    /**
     * Erstellt ein neues Repository mit einer bestehenden JDBC-Verbindung.
     *
     * @param connection aktive Datenbankverbindung
     */
    public SpielerRepository(Connection connection) {
        this.connection = connection;
    }
    /**
     * Lädt einen Spieler anhand seiner eindeutigen ID.
     *
     * @param id die Spieler-ID
     * @return ein vollständig rekonstruiertes {@link Spieler}-Objekt oder {@code null}, falls kein Eintrag existiert
     * @throws SQLException wenn ein Datenbankfehler auftritt
     */
    public Spieler findById(String id) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                ("""
                select * 
                from Spieler 
                where id = ? 
                """);
        stmt.setString(1,id);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return
                new Spieler.AllDataBuilder()
                        .id(rs.getString("id"))
                        .benutzername(rs.getString("benutzername"))
                        .vorName(rs.getString("vorName"))
                        .nachName(rs.getString("nachName"))
                        .passwortHash(rs.getString("passwortHash"))
                        .email(rs.getString("email"))
                        .status(SpielerStatus.valueOf(rs.getString("status")))
                        .anzahlGespielteSpiele(rs.getInt("anzahlGespielteSpiele"))
                        .anzahlGewonneneSpiel(rs.getInt("anzahlGewonneneSpiele"))
                        .token(rs.getString("token"))
                        .activationTokenExpiresAt(rs.getTimestamp("activationTokenExpiresAt").toLocalDateTime())
                        .build();
    }

    /**
     * Speichert einen neuen Spieler in der Datenbank.
     *
     * @param spieler das zu persistierende Spielerobjekt
     * @throws SQLException wenn ein Fehler beim Ausführen des INSERT-Statements auftritt
     */
    public void save(Spieler spieler) throws SQLException {
        PreparedStatement smt = connection.prepareStatement(
                """
            insert into Spieler (benutzername, vorName, nachName, passwortHash, email, status, anzahlGewonneneSpiele, anzahlGespielteSpiele,
                                 id, token, activationTokenExpiresAt)
            values (?,?,?,?,?,?,?,?,?,?,?)
            """);
        smt.setString(1, spieler.getBenutzername());
        smt.setString(2, spieler.getVorName());
        smt.setString(3, spieler.getNachName());
        smt.setString(4,spieler.getPasswortHash());
        smt.setString(5,spieler.getEmail());
        smt.setString(6,spieler.getStatus().toString());
        smt.setInt(7,spieler.getAnzahlGewonneneSpiel());
        smt.setInt(8,spieler.getAnzahlGespielteSpiele());
        smt.setString(9,spieler.getId());
        smt.setString(10,spieler.getToken());
        smt.setTimestamp(11, Timestamp.valueOf(spieler.getActivationTokenExpiresAt()));

        smt.executeUpdate();

    }
    /**
     * Löscht einen Spieler anhand seines Objekts.
     *
     * @param spieler der zu löschende Spieler
     * @throws SQLException wenn ein Fehler beim Löschen auftritt
     */
    public void delete(Spieler spieler) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                ("""
                delete from Spieler 
                where id = ? 
                """);
        stmt.setString(1,spieler.getId());
        stmt.executeUpdate();
    }

    /**
     * Lädt einen Spieler anhand seines Benutzernamens.
     *
     * @param name der Benutzername
     * @return ein {@link Spieler}-Objekt oder {@code null}, falls kein Eintrag existiert
     * @throws SQLException wenn ein Datenbankfehler auftritt
     */
    public Spieler findByUserName(String name) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                ("""
                select *
                from Spieler
                where benutzername = ?
               """);
        stmt.setString(1,name);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return
                new Spieler.AllDataBuilder()
                        .id(rs.getString("id"))
                        .benutzername(rs.getString("benutzername"))
                        .vorName(rs.getString("vorName"))
                        .nachName(rs.getString("nachName"))
                        .passwortHash(rs.getString("passwortHash"))
                        .email(rs.getString("email"))
                        .status(SpielerStatus.valueOf(rs.getString("status")))
                        .anzahlGespielteSpiele(rs.getInt("anzahlGespielteSpiele"))
                        .anzahlGewonneneSpiel(rs.getInt("anzahlGewonneneSpiele"))
                        .token(rs.getString("token"))
                        .activationTokenExpiresAt((rs.getTimestamp("activationTokenExpiresAt")).toLocalDateTime())
                        .build();
    }
    /**
     * Prüft, ob ein Benutzername bereits existiert.
     *
     * @param name der zu prüfende Benutzername
     * @return {@code true}, wenn ein Spieler mit diesem Namen existiert, sonst {@code false}
     * @throws SQLException wenn ein Datenbankfehler auftritt
     */
    public boolean exists(String name) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                ("""
                select * from Spieler
                where  benutzername = ?
                """);
        stmt.setString(1,name);
        ResultSet rs = stmt.executeQuery();
        return rs.next();
    }
    /**
     * Lädt einen Spieler anhand seines Aktivierungstokens.
     *
     * @param token Aktivierungstoken
     * @return ein {@link Spieler}-Objekt oder {@code null}, falls kein Eintrag existiert
     * @throws SQLException wenn ein Datenbankfehler auftritt
     */
    public Spieler findByToken(String token) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                ("""
                    select * from Spieler 
                    where token = ? 
                    """);
        stmt.setString(1,token);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        return
                new Spieler.AllDataBuilder()
                        .id(rs.getString("id"))
                        .benutzername(rs.getString("benutzername"))
                        .vorName(rs.getString("vorName"))
                        .nachName(rs.getString("nachName"))
                        .passwortHash(rs.getString("passwortHash"))
                        .email(rs.getString("email"))
                        .status(SpielerStatus.valueOf(rs.getString("status")))
                        .anzahlGespielteSpiele(rs.getInt("anzahlGespielteSpiele"))
                        .anzahlGewonneneSpiel(rs.getInt("anzahlGewonneneSpiele"))
                        .token(rs.getString("token"))
                        .activationTokenExpiresAt((rs.getTimestamp("activationTokenExpiresAt")).toLocalDateTime())
                        .build();
    }

    public List<Spieler> getBestSpieler() throws SQLException {
        List<Spieler> bestSpieler = new ArrayList<Spieler>();
        PreparedStatement stmt = connection.prepareStatement
                ("""
                select * from Spieler
                order by ANZAHLGEWONNENESPIELE desc 
                """);
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            bestSpieler.add(
                    new Spieler.AllDataBuilder()
                            .id(rs.getString("id"))
                            .benutzername(rs.getString("benutzername"))
                            .vorName(rs.getString("vorName"))
                            .nachName(rs.getString("nachName"))
                            .passwortHash(rs.getString("passwortHash"))
                            .email(rs.getString("email"))
                            .status(SpielerStatus.valueOf(rs.getString("status")))
                            .anzahlGespielteSpiele(rs.getInt("anzahlGespielteSpiele"))
                            .anzahlGewonneneSpiel(rs.getInt("anzahlGewonneneSpiele"))
                            .token(rs.getString("token"))
                            .activationTokenExpiresAt((rs.getTimestamp("activationTokenExpiresAt")).toLocalDateTime())
                            .build()
            );
        }
        return  bestSpieler;
    }
    /**
     * Gibt die Top 10 Spieler (nach Anzahl der gewonnenen Spiele) zurück.
     *
     * @return Liste der besten Spieler (max. 10)
     * @throws SQLException Bei Datenbankfehlern
     */
    public List<BestSpieler> getTop10Spieler() throws SQLException {
        PreparedStatement stmt = connection.prepareStatement(
                "SELECT benutzername, anzahlGewonneneSpiele " +
                        "FROM Spieler " +
                        "ORDER BY anzahlGewonneneSpiele DESC " +
                        "LIMIT 10"
        );

        ResultSet rs = stmt.executeQuery();
        List<BestSpieler> top10 = new ArrayList<>();

        while (rs.next()) {
            BestSpieler spieler = new BestSpieler(
                    rs.getString("benutzername"),
                    rs.getInt("anzahlGewonneneSpiele")
            );
            top10.add(spieler);
        }

        return top10;
    }
}
