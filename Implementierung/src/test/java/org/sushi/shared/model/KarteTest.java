package org.sushi.sahred.model;

import org.junit.Test;
import org.sushi.sahred.enums.KartenTyp;
import static org.junit.Assert.*;

/**
 * Tests for abstracts Class Karte.
 * 
 * equivalent classes:
 * 1. KartenTyp = null -> Exception
 * 2. KartenTyp = gültig -> Ok
 */


public class KarteTest {

    @Test(expected = IllegalArgumentException.class)
    public void testKarteWithNullTyp(){
        new Testkarte(null);
    }

    @Test
    public void testKarteWithValidTyp(){
        Karte karte = new Testkarte(KartenTyp.MAKI);
        assertEquals(KartenTyp.MAKI, karte.getTyp());
    }

    @Test
    public void testKarteNotNull(){
        Karte karte = new Testkarte(KartenTyp.NIGIRI);
        assertNotNull(karte);
    }
}


/**
 * concret implementation for Tests of the abstract class Karte.
 */

class Testkarte extends Karte {
    public Testkarte(KartenTyp typ){
        super(typ);
    }

    @override
    public int berechnePunkte(Spieler spieler){
        return 0;
    }
}