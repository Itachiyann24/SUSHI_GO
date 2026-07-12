package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StartGameDTOTest {
    @Test
    void testConstructor() {
        StartGameDTO dto = new StartGameDTO("room1", "host1");
        assertNotNull(dto);
        assertEquals("room1", dto.raumName());
        assertEquals("host1", dto.host());
    }
}
