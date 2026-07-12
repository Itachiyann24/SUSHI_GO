package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JoinRoomDTOTest {
    @Test
    void testConstructor() {
        JoinRoomDTO dto = new JoinRoomDTO("room1", "player1", "pass");
        assertNotNull(dto);
        assertEquals("room1", dto.raumName());
        assertEquals("player1", dto.benutzername());
        assertEquals("pass", dto.passwort());
    }

    @Test
    void testWithEmptyPassword() {
        JoinRoomDTO dto = new JoinRoomDTO("room1", "player1", "");
        assertEquals("", dto.passwort());
    }
}
