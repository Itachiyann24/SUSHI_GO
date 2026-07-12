package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AddBotDTOTest {
    @Test
    void testConstructor() {
        AddBotDTO dto = new AddBotDTO("room1", "host1", "Einfach");
        assertNotNull(dto);
        assertEquals("room1", dto.raumName());
        assertEquals("host1", dto.host());
        assertEquals("Einfach", dto.botType());
    }

    @Test
    void testWithComplexBot() {
        AddBotDTO dto = new AddBotDTO("room1", "host1", "Komplex");
        assertEquals("Komplex", dto.botType());
    }
}
