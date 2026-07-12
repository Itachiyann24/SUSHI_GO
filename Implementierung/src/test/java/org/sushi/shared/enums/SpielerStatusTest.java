package org.sushi.shared.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpielerStatusTest {
    @Test
    void testValues() {
        assertNotNull(SpielerStatus.values());
        assertTrue(SpielerStatus.values().length >= 5);
    }
    @Test
    void testValueOf() {
        assertEquals(SpielerStatus.ONLINE, SpielerStatus.valueOf("ONLINE"));
        assertEquals(SpielerStatus.OFFLINE, SpielerStatus.valueOf("OFFLINE"));
        assertEquals(SpielerStatus.IM_SPIEL, SpielerStatus.valueOf("IM_SPIEL"));
    }
}
