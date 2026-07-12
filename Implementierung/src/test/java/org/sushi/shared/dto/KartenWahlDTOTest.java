package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KartenWahlDTOTest {
    @Test
    void testConstructor() {
        KartenWahlDTO dto = new KartenWahlDTO("room1", "player1", 0, "Maki", 1, 1);
        assertNotNull(dto);
        assertEquals("room1", dto.raumName());
        assertEquals("player1", dto.spielerName());
        assertEquals(0, dto.kartenIndex());
        assertEquals("Maki", dto.kartenName());
        assertEquals(1, dto.runde());
        assertEquals(1, dto.zug());
    }

    @Test
    void testWithNegativeIndex() {
        KartenWahlDTO dto = new KartenWahlDTO("room1", "player1", -1, "Maki", 1, 1);
        assertNotNull(dto);
        assertEquals(-1, dto.kartenIndex());
    }
}
