package org.sushi.shared.model.karten;

import org.junit.Test;
import org.sushi.shared.model.Spieler;
import static org.junit.Assert.*;

/**
 * Tests for Sashimi Card.
 * 
 * equivalent classes:
 * 1. 0-2 Sashimi → 0 Points
 * 2. 3 Sashimi → 10 Points
 * 3. 6 Sashimi → 20 Points (2 Sets)
 */
public class SashimiTest {
    
    @Test
    public void testEinSashimiBringtKeinePunkte() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Sashimi());
        
        assertEquals(0, new Sashimi().berechnePunkte(spieler));
    }
    
    @Test
    public void testZweiSashimiBringenKeinePunkte() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Sashimi());
        spieler.karteAusspielen(new Sashimi());
        
        assertEquals(0, new Sashimi().berechnePunkte(spieler));
    }
    
    @Test
    public void testDreiSashimiBringen10Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 3; i++) {
            spieler.karteAusspielen(new Sashimi());
        }
        
        assertEquals(10, new Sashimi().berechnePunkte(spieler));
    }
    
    @Test
    public void testSechsSashimiBringen20Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 6; i++) {
            spieler.karteAusspielen(new Sashimi());
        }
        
        assertEquals(20, new Sashimi().berechnePunkte(spieler));
    }
}