package org.sushi.server.repository;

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


    public void save(String hostId, String raumId) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                (
                        """
                            insert into spielerRaum (id ,raumId)
                            values (?,?)
                            """
                );
        stmt.setString(1, hostId);
        stmt.setString(2, raumId);
        stmt.executeUpdate();
    }

    public void deleteUser(String hostId) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                (
                        """
                            delete from  spielerRaum where id = ?
                            """
                );
        stmt.setString(1, hostId);
        stmt.executeUpdate();
    }

    public void delete(String raumId) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                (
                        """
                            delete from  spielerRaum where id = ?
                            """
                );
        stmt.setString(1, raumId);
        stmt.executeUpdate();
    }

    public List<String> getAllMembersId(String raumId) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement
                (
                        """
                            select id
                            from spilerRaum 
                            where raumId = ?
                            """
                );
        stmt.setString(1, raumId);
        ResultSet rs = stmt.executeQuery();
        if(!rs.next()){ return null; }
        List<String> list = new ArrayList<>();
        while(rs.next()){
            list.add(rs.getString("id"));
        }
        return list;
    }
}

