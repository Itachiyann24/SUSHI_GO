package org.sushi.shared.model.karten;

import org.junit.Test;
import org.sushi.shared.model.Spieler;
import static org.junit.Assert.*;

/**
 * Tests für Muschel-Karte (Dumplings).
 * 
 * Äquivalenzklassen (progressive Punktevergabe):
 * 1. 1 Muschel → 1 Punkt
 * 2. 2 Muscheln → 3 Punkte
 * 3. 3 Muscheln → 6 Punkte
 * 4. 4 Muscheln → 10 Punkte
 * 5. 5+ Muscheln → 15 Punkte (Maximum)
 */
public class MuschelTest {
    
    @Test
    public void testEineMuschelBringt1Punkt() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Muschel());
        
        assertEquals(1, new Muschel().berechnePunkte(spieler));
    }
    
    @Test
    public void testZweiMuschelnBringen3Punkte() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Muschel());
        spieler.karteAusspielen(new Muschel());
        
        assertEquals(3, new Muschel().berechnePunkte(spieler));
    }
    
    @Test
    public void testDreiMuschelnBringen6Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 3; i++) {
            spieler.karteAusspielen(new Muschel());
        }
        
        assertEquals(6, new Muschel().berechnePunkte(spieler));
    }
    
    @Test
    public void testVierMuschelnBringen10Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 4; i++) {
            spieler.karteAusspielen(new Muschel());
        }
        
        assertEquals(10, new Muschel().berechnePunkte(spieler));
    }
    
    @Test
    public void testFuenfMuschelnBringen15Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 5; i++) {
            spieler.karteAusspielen(new Muschel());
        }
        
        assertEquals(15, new Muschel().berechnePunkte(spieler));
    }
    
    @Test
    public void testSechsMuschelnBringenAuch15Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 6; i++) {
            spieler.karteAusspielen(new Muschel());
        }
        
        // Maximum bleibt bei 15
        assertEquals(15, new Muschel().berechnePunkte(spieler));
    }
    
    @Test
    public void testZehnMuschelnBringenAuch15Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 10; i++) {
            spieler.karteAusspielen(new Muschel());
        }
        
        // Maximum bleibt bei 15
        assertEquals(15, new Muschel().berechnePunkte(spieler));
    }
}