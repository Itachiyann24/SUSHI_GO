package org.sushi.shared.model.karten;

import org.junit.Test;
import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Spieler;
import static org.junit.Assert.*;

/**
 * Tests für Nigiri-Karte.
 * 
 * Äquivalenzklassen:
 * 1. Nigiri-Typ = EI → 1 Punkt
 * 2. Nigiri-Typ = LACHS → 2 Punkte
 * 3. Nigiri-Typ = THUNFISCH → 3 Punkte
 * 4. Mit Wasabi → Punkte * 3
 * 5. Ohne Wasabi → Normale Punkte
 */
public class NigiriTest {
    
    @Test
    public void testEiNigiriBringt1Punkt() {
        Spieler spieler = new Spieler("Test");
        Nigiri nigiri = new Nigiri(NigiriTyp.EI);
        spieler.karteAusspielen(nigiri);
        
        assertEquals(1, nigiri.berechnePunkte(spieler));
    }
    
    @Test
    public void testLachsNigiriBringt2Punkte() {
        Spieler spieler = new Spieler("Test");
        Nigiri nigiri = new Nigiri(NigiriTyp.LACHS);
        spieler.karteAusspielen(nigiri);
        
        assertEquals(2, nigiri.berechnePunkte(spieler));
    }
    
    @Test
    public void testThunfischNigiriBringt3Punkte() {
        Spieler spieler = new Spieler("Test");
        Nigiri nigiri = new Nigiri(NigiriTyp.THUNFISCH);
        spieler.karteAusspielen(nigiri);
        
        assertEquals(3, nigiri.berechnePunkte(spieler));
    }
    
    @Test
    public void testNigiriMitWasabiVerdreifacht() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Wasabi());
        Nigiri nigiri = new Nigiri(NigiriTyp.THUNFISCH);
        spieler.karteAusspielen(nigiri);
        
        // 3 Punkte * 3 = 9
        assertEquals(9, nigiri.berechnePunkte(spieler));
    }
    
    @Test
    public void testNigiriOhneWasabi() {
        Spieler spieler = new Spieler("Test");
        Nigiri nigiri = new Nigiri(NigiriTyp.LACHS);
        spieler.karteAusspielen(nigiri);
        
        // Kein Wasabi, normale 2 Punkte
        assertEquals(2, nigiri.berechnePunkte(spieler));
    }
    
    @Test
    public void testNigiriTypIstKorrekt() {
        Nigiri nigiri = new Nigiri(NigiriTyp.EI);
        assertEquals(KartenTyp.NIGIRI, nigiri.getTyp());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testNigiriMitNullTyp() {
        new Nigiri(null);
    }
    
    @Test
    public void testZweitesNigiriNutztKeinWasabi() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Wasabi());
        spieler.karteAusspielen(new Nigiri(NigiriTyp.THUNFISCH)); // Verbraucht Wasabi
        
        Nigiri zweites = new Nigiri(NigiriTyp.LACHS);
        spieler.karteAusspielen(zweites);
        
        // Nur 2 Punkte, Wasabi ist bereits verbraucht
        assertEquals(2, zweites.berechnePunkte(spieler));
    }
}