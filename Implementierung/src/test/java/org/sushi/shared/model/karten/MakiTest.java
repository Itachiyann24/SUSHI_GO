package org.sushi.shared.model.karten;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MakiTest {
    @Test
    void testConstructorWith1Rolle() {
        Maki maki = new Maki(1);
        assertNotNull(maki);
        assertEquals(1, maki.getRollen());
        assertEquals("Maki (1 Rollen)", maki.getName());
    }

    @Test
    void testConstructorWith2Rollen() {
        Maki maki = new Maki(2);
        assertNotNull(maki);
        assertEquals(2, maki.getRollen());
        assertEquals("Maki (2 Rollen)", maki.getName());
    }

    @Test
    void testConstructorWith3Rollen() {
        Maki maki = new Maki(3);
        assertNotNull(maki);
        assertEquals(3, maki.getRollen());
        assertEquals("Maki (3 Rollen)", maki.getName());
    }

    @Test
    void testInvalidRollen0ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Maki(0));
    }

    @Test
    void testInvalidRollen4ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Maki(4));
    }

    @Test
    void testGetTyp() {
        Maki maki = new Maki(2);
        assertNotNull(maki.getTyp());
    }

    @Test
    void testToString() {
        Maki maki = new Maki(2);
        assertTrue(maki.toString().contains("Maki"));
    }
}
