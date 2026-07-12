package org.sushi.shared.model;

import org.junit.jupiter.api.Test;
import org.sushi.shared.enums.KartenTyp;
import static org.junit.jupiter.api.Assertions.*;

class KarteTest {
    @Test
    void testDummyKarteConstructor() {
        DummyKarte karte = new DummyKarte("Test", KartenTyp.MAKI);
        assertNotNull(karte);
        assertEquals("Test", karte.getName());
        assertEquals(KartenTyp.MAKI, karte.getTyp());
    }

    @Test
    void testDummyKarteWithWert() {
        DummyKarte karte = new DummyKarte("Test", KartenTyp.NIGIRI, 3);
        assertEquals(3, karte.getWert());
    }
}
