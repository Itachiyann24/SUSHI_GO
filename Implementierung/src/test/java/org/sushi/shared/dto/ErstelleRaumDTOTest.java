package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ErstelleRaumDTOTest {
    @Test
    void testConstructor() {
        ErstelleRaumDTO dto = new ErstelleRaumDTO("room1", "pass", 4, 30, "host1");
        assertNotNull(dto);
        assertEquals("room1", dto.raumName());
        assertEquals("pass", dto.passwort());
        assertEquals(4, dto.maxSpieler());
        assertEquals(30, dto.timer());
        assertEquals("host1", dto.host());
    }

    @Test
    void testWithEmptyPassword() {
        ErstelleRaumDTO dto = new ErstelleRaumDTO("room1", "", 4, 30, "host1");
        assertNotNull(dto);
        assertEquals("", dto.passwort());
    }
}
