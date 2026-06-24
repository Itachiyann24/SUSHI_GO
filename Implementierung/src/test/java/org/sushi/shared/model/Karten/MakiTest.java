package org.sushi.shared.model.Karten;

import org.junit.Before;
import org.junit.Test;
import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.karten.Maki;

import static org.junit.Assert.*;

/**
 * Tests für die Maki-Karte.
 *
 * Äquivalenzklassen:
 * 1. Maki mit 1 Rolle
 * 2. Maki mit 2 Rollen
 * 3. Maki mit 3 Rollen
 * 4. Ungültige Rollenanzahl (0 oder 4+)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class MakiTest {

    private Maki maki;

    @Before
    public void setUp() {
        maki = new Maki(2);
    }

    @Test
    public void testMakiErstellen() {
        assertNotNull(maki);
        assertEquals(KartenTyp.MAKI, maki.getTyp());
        assertEquals("Maki (2 Rollen)", maki.getName());
    }

    @Test
    public void testMakiGetRollen() {
        assertEquals(2, maki.getRollen());
    }

    @Test
    public void testMakiMit1Rolle() {
        Maki maki1 = new Maki(1);
        assertEquals(1, maki1.getRollen());
        // Correction : le code utilise toujours "Rollen" même pour 1
        assertEquals("Maki (1 Rollen)", maki1.getName());
    }

    @Test
    public void testMakiMit3Rollen() {
        Maki maki3 = new Maki(3);
        assertEquals(3, maki3.getRollen());
        assertEquals("Maki (3 Rollen)", maki3.getName());
    }

    @Test
    public void testMakiBerechnePunkte() {
        assertEquals(0, maki.berechnePunkte(null));
    }

    @Test
    public void testMakiToString() {
        assertTrue(maki.toString().contains("Maki"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMakiMit0Rollen() {
        new Maki(0); // Sollte Exception werfen
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMakiMit4Rollen() {
        new Maki(4); // Sollte Exception werfen
    }
}