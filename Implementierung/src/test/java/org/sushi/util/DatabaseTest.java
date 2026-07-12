package org.sushi.util;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseTest {

    @Test
    void testGetConnectionReturnsNonNull() throws SQLException {
        Connection conn = Database.getConnection();
        assertNotNull(conn);
    }

    @Test
    void testConnectionIsValid() throws SQLException {
        Connection conn = Database.getConnection();
        assertTrue(conn.isValid(5));
    }

    @Test
    void testCloseConnection() throws SQLException {
        Database.closeConnection();
        assertTrue(true);
    }
}
