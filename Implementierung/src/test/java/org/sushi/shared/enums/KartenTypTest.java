package org.sushi.shared.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KartenTypTest {
    @Test
    void testValues() {
        assertNotNull(KartenTyp.values());
        assertTrue(KartenTyp.values().length >= 8);
    }

    @Test
    void testValueOf() {
        assertEquals(KartenTyp.MAKI, KartenTyp.valueOf("MAKI"));
        assertEquals(KartenTyp.TEMPURA, KartenTyp.valueOf("TEMPURA"));
        assertEquals(KartenTyp.NIGIRI, KartenTyp.valueOf("NIGIRI"));
        assertEquals(KartenTyp.WASABI, KartenTyp.valueOf("WASABI"));
        assertEquals(KartenTyp.PUDDING, KartenTyp.valueOf("PUDDING"));
        assertEquals(KartenTyp.TEIGTASCHE, KartenTyp.valueOf("TEIGTASCHE"));
        assertEquals(KartenTyp.STAEBCHE, KartenTyp.valueOf("STAEBCHE"));
        assertEquals(KartenTyp.SASHIMI, KartenTyp.valueOf("SASHIMI"));
    }
}
