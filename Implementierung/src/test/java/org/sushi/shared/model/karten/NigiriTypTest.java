package org.sushi.shared.model.karten;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NigiriTypTest {
    @Test
    void testValues() {
        assertNotNull(NigiriTyp.values());
        assertEquals(3, NigiriTyp.values().length);
    }
    @Test
    void testGetPunkte() {
        assertEquals(1, NigiriTyp.EI.getPunkte());
        assertEquals(2, NigiriTyp.LACHS.getPunkte());
        assertEquals(3, NigiriTyp.THUNFISCH.getPunkte());
    }
}
