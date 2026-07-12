package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeleteRoomDTOTest {
    @Test
    void testConstructor() {
        DeleteRoomDTO dto = new DeleteRoomDTO("room1", "host1");
        assertNotNull(dto);
        assertEquals("room1", dto.raumName());
        assertEquals("host1", dto.host());
    }

    @Test
    void testWithNullValues() {
        DeleteRoomDTO dto = new DeleteRoomDTO(null, null);
        assertNotNull(dto);
        assertNull(dto.raumName());
        assertNull(dto.host());
    }
}
