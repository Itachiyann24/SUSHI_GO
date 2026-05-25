package org.sushi.shared.model.karten;

import org.junit.Test;
import org.sushi.shared.model.Spieler;
import static org.junit.Assert.*;

/**
 * Tests for Tempura Card.
 * 
 * equivalent classes:
 * 1. 0 Tempura → 0 Points
 * 2. 1 Tempura → 0 Points
 * 3. 2 Tempura → 5 Points
 * 4. 3 Tempura → 5 Points (just 1 Set)
 * 5. 4 Tempura → 10 Points (2 Sets)
 */
public class TempuraTest {
    
    @Test
    public void testEinzelTempuraBringtKeinePunkte() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Tempura());
        
        assertEquals(0, new Tempura().berechnePunkte(spieler));
    }
    
    @Test
    public void testZweiTempuraBringen5Punkte() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Tempura());
        spieler.karteAusspielen(new Tempura());
        
        assertEquals(5, new Tempura().berechnePunkte(spieler));
    }
    
    @Test
    public void testVierTempuraBringen10Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 4; i++) {
            spieler.karteAusspielen(new Tempura());
        }
        
        assertEquals(10, new Tempura().berechnePunkte(spieler));
    }
}