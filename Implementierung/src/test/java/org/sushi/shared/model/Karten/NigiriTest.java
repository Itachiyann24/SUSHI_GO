package org.sushi.shared.model.Karten;

import org.junit.Before;
import org.junit.Test;
import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.karten.Nigiri;
import org.sushi.shared.model.karten.NigiriTyp;

import static org.junit.Assert.*;

/**
 * Tests für die Nigiri-Karte.
 * 
 * Äquivalenzklassen:
 * 1. Nigiri mit Lachs (2 Punkte)
 * 2. Nigiri mit Thunfisch (3 Punkte)
 * 3. Nigiri mit Ei (1 Punkt)
 * 
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class NigiriTest {

    private Nigiri nigiri;

    @Before
    public void setUp() {
        nigiri = new Nigiri(NigiriTyp.LACHS);
    }

    @Test
    public void testNigiriErstellen() {
        assertNotNull(nigiri);
        assertEquals(KartenTyp.NIGIRI, nigiri.getTyp());
    }

    @Test
    public void testNigiriLachsWert() {
        Nigiri nigiriLachs = new Nigiri(NigiriTyp.LACHS);
        assertEquals(2, nigiriLachs.getWert());
        // Le code utilise des majuscules
        assertEquals("Nigiri (LACHS)", nigiriLachs.getName());
    }

    @Test
    public void testNigiriThunfischWert() {
        Nigiri nigiriThunfisch = new Nigiri(NigiriTyp.THUNFISCH);
        assertEquals(3, nigiriThunfisch.getWert());
        assertEquals("Nigiri (THUNFISCH)", nigiriThunfisch.getName());
    }

    @Test
    public void testNigiriEiWert() {
        Nigiri nigiriEi = new Nigiri(NigiriTyp.EI);
        assertEquals(1, nigiriEi.getWert());
        assertEquals("Nigiri (EI)", nigiriEi.getName());
    }

    @Test
    public void testNigiriBerechnePunkte() {
        assertEquals(2, nigiri.berechnePunkte(null));
    }
}
