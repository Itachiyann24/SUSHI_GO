package org.sushi.shared.model.karten;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NigiriTest {
    @Test
    void testConstructorWithEi() {
        Nigiri nigiri = new Nigiri(NigiriTyp.EI);
        assertNotNull(nigiri);
        assertEquals(1, nigiri.getWert());
        assertEquals("Nigiri (EI)", nigiri.getName());
        assertEquals(NigiriTyp.EI, nigiri.getNigiriTyp());
    }

    @Test
    void testConstructorWithLachs() {
        Nigiri nigiri = new Nigiri(NigiriTyp.LACHS);
        assertNotNull(nigiri);
        assertEquals(2, nigiri.getWert());
        assertEquals("Nigiri (LACHS)", nigiri.getName());
        assertEquals(NigiriTyp.LACHS, nigiri.getNigiriTyp());
    }

    @Test
    void testConstructorWithThunfisch() {
        Nigiri nigiri = new Nigiri(NigiriTyp.THUNFISCH);
        assertNotNull(nigiri);
        assertEquals(3, nigiri.getWert());
        assertEquals("Nigiri (THUNFISCH)", nigiri.getName());
        assertEquals(NigiriTyp.THUNFISCH, nigiri.getNigiriTyp());
    }

    @Test
    void testGetTyp() {
        Nigiri nigiri = new Nigiri(NigiriTyp.LACHS);
        assertNotNull(nigiri.getTyp());
    }

    @Test
    void testBerechnePunkte() {
        Nigiri nigiri = new Nigiri(NigiriTyp.THUNFISCH);
        assertEquals(3, nigiri.berechnePunkte(null));
    }
}
