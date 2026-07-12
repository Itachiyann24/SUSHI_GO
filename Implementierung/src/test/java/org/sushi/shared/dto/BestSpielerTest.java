package org.sushi.shared.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BestSpielerTest {
    @Test
    void testConstructor() {
        BestSpieler dto = new BestSpieler("player1", 10);
        assertNotNull(dto);
        assertEquals("player1", dto.benutzerName());
        assertEquals(10, dto.anzahlGewonneneSpiele());
    }

    @Test
    void testWithZeroWins() {
        BestSpieler dto = new BestSpieler("player1", 0);
        assertEquals(0, dto.anzahlGewonneneSpiele());
    }
}
