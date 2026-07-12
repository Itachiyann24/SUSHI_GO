package org.sushi.shared.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StatusRaumTest {
    @Test
    void testValues() {
        assertNotNull(StatusRaum.values());
        assertEquals(3, StatusRaum.values().length);
    }
    @Test
    void testValueOf() {
        assertEquals(StatusRaum.WARTEND, StatusRaum.valueOf("WARTEND"));
        assertEquals(StatusRaum.LAUFEND, StatusRaum.valueOf("LAUFEND"));
        assertEquals(StatusRaum.BEENDET, StatusRaum.valueOf("BEENDET"));
    }
}
