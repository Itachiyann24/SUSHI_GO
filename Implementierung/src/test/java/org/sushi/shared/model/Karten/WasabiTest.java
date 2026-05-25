package org.sushi.shared.model.karten;

import org.junit.Test;
import org.sushi.shared.model.Spieler;
import static org.junit.Assert.*;

/**
 * Tests für Wasabi-Karte.
 * 
 * Äquivalenzklassen:
 * 1. Wasabi alleine → 0 Punkte
 * 2. Wasabi + Nigiri → Nigiri-Punkte * 3
 * 3. Wasabi nur einmal verwendbar
 * 4. Mehrere Wasabi stapelbar
 */
public class WasabiTest {
    
    @Test
    public void testWasabiAlleineBringtKeinePunkte() {
        Spieler spieler = new Spieler("Test");
        Wasabi wasabi = new Wasabi();
        spieler.karteAusspielen(wasabi);
        
        assertEquals(0, wasabi.berechnePunkte(spieler));
    }
    
    @Test
    public void testWasabiIstNichtVerbraucht() {
        Spieler spieler = new Spieler("Test");
        Wasabi wasabi = new Wasabi();
        spieler.karteAusspielen(wasabi);
        
        assertFalse(wasabi.istVerbraucht());
    }
    
    @Test
    public void testWasabiWirdVerbrauchtNachNigiri() {
        Spieler spieler = new Spieler("Test");
        Wasabi wasabi = new Wasabi();
        spieler.karteAusspielen(wasabi);
        spieler.karteAusspielen(new Nigiri(NigiriTyp.LACHS));
        
        assertTrue(wasabi.istVerbraucht());
    }
    
    @Test
    public void testMehrereWasabiUnabhaengig() {
        Spieler spieler = new Spieler("Test");
        Wasabi wasabi1 = new Wasabi();
        Wasabi wasabi2 = new Wasabi();
        
        spieler.karteAusspielen(wasabi1);
        spieler.karteAusspielen(wasabi2);
        spieler.karteAusspielen(new Nigiri(NigiriTyp.EI)); // Verbraucht wasabi1
        
        assertTrue(wasabi1.istVerbraucht());
        assertFalse(wasabi2.istVerbraucht());
    }
    
    @Test
    public void testWasabiTypIstKorrekt() {
        Wasabi wasabi = new Wasabi();
        assertEquals(KartenTyp.WASABI, wasabi.getTyp());
    }
}