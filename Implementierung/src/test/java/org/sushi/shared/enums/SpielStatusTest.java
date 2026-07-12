package org.sushi.shared.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpielStatusTest {
    @Test
    void testValues() {
        assertNotNull(SpielStatus.values());
        assertEquals(2, SpielStatus.values().length);
    }
    @Test
    void testValueOf() {
        assertEquals(SpielStatus.LAEUFT, SpielStatus.valueOf("LAEUFT"));
        assertEquals(SpielStatus.BEENDET, SpielStatus.valueOf("BEENDET"));
    }
}
