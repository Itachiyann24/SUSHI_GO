package org.sushi.shared.model.karten;

import org.junit.Test;
import org.sushi.shared.enums.KartenTyp;
import static org.junit.Assert.*;

/**
 * Tests for Maki Card.
 * 
 * equivalent classes:
 * 1. Role = 0 → not valid
 * 2. Role = 1-3 → valid
 * 3. Role > 3 → not valid
 */
public class MakiTest {
    
    @Test(expected = IllegalArgumentException.class)
    public void testMakiWith0Rolls() {
        new Maki(0);
    }
    
    @Test
    public void testMakiWith1Roll() {
        Maki maki = new Maki(1);
        assertEquals(1, maki.getAnzahlRollen());
    }
    
    @Test
    public void testMakiWith2Rolls() {
        Maki maki = new Maki(2);
        assertEquals(2, maki.getAnzahlRollen());
    }
    
    @Test
    public void testMakiWith3Rolls() {
        Maki maki = new Maki(3);
        assertEquals(3, maki.getAnzahlRollen());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testMakiWith4Rolls() {
        new Maki(4);
    }
    
    @Test
    public void testMakiTypIstKorrekt() {
        Maki maki = new Maki(2);
        assertEquals(KartenTyp.MAKI, maki.getTyp());
    }
}