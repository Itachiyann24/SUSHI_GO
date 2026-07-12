package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RemoveBotDTOTest {
    @Test
    void testConstructor() {
        RemoveBotDTO dto = new RemoveBotDTO("room1", "host1", "bot1");
        assertNotNull(dto);
        assertEquals("room1", dto.raumName());
        assertEquals("host1", dto.host());
        assertEquals("bot1", dto.botName());
    }
}
