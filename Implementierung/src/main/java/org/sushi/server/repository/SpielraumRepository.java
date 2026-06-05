package org.sushi.server.repository;

import org.sushi.shared.enums.StatusRaum;
import org.sushi.shared.model.Spielraum;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SpielraumRepository {
    private final Connection connection;

    public SpielraumRepository(Connection connection) {
        this.connection = connection;
    }


    public List<Spielraum> getAllSpielraeume() throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                ("""
                select * 
                from Spielraum 
                """);
        ResultSet rs = stmt.executeQuery();
        List<Spielraum> spielraumList = new ArrayList<>();
        if(!rs.next()) {return null; }
        while (rs.next()) {
            Spielraum spielraum =
                    new Spielraum(
                            rs.getString("raumId"),
                            rs.getString("name"),
                            rs.getString("passwort"),
                            rs.getInt("maxSpieler"),
                            rs.getBoolean("isPrivat"),
                            StatusRaum.valueOf(rs.getString("status")),
                            rs.getInt("timerEinstellung"),
                            rs.getString("hostId")
                    );
            spielraumList.add(spielraum);
        }
        return  spielraumList;
    }

    public void delete(Spielraum spielraum) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("""
                delete from Spieler
                where raumId = ?
        """);
        stmt.setString(1, spielraum.getRaumId());
        stmt.executeUpdate();
    }

    public void save(Spielraum spielraum) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement("""
                insert into Spielraum ( raumId, name, maxSpieler, isPrivat, passwort, hostId, status, timerEinstellung)
                values (?, ?, ?, ?, ?, ?, ?, ?)               \s
               """);
        stmt.setString(1, spielraum.getRaumId());
        stmt.setString(2, spielraum.getName());
        stmt.setInt(3, spielraum.getMaxSpieler());
        stmt.setBoolean(4, spielraum.isPrivat());
        stmt.setString(5,spielraum.getPassWort());
        stmt.setString(6,spielraum.getHostId());
        stmt.setString(7,spielraum.getStatus().toString());
        stmt.setInt(8,spielraum.getTimerEinstellung());

        stmt.executeUpdate();
    }

    public Spielraum findById(String id) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                ("""
                select * 
                from Spielraum 
                where id = ? 
                """);
        stmt.setString(1,id);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) {return null ; }
        return
                new Spielraum(
                        rs.getString("raumId"),
                        rs.getString("name"),
                        rs.getString("passwort"),
                        rs.getInt("maxSpieler"),
                        rs.getBoolean("isPrivat"),
                        StatusRaum.valueOf(rs.getString("status")),
                        rs.getInt("timerEinstellung"),
                        rs.getString("hostId")
                );
    }

    public Spielraum findByName(String name) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                ("""
                select * 
                from Spielraum
                where name = ?
                """);
        stmt.setString(1,name);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) {return null; }
        return
                new Spielraum(
                        rs.getString("raumId"),
                        rs.getString("name"),
                        rs.getString("passwort"),
                        rs.getInt("maxSpieler"),
                        rs.getBoolean("isPrivat"),
                        StatusRaum.valueOf(rs.getString("status")),
                        rs.getInt("timerEinstellung"),
                        rs.getString("hostId")
                );
    }
}
