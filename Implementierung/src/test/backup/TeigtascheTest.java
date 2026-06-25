package org.sushi.shared.model.karten;

import org.junit.Test;
import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Spieler;
import static org.junit.Assert.*;

/**
 * Tests für Teigtasche-Karte (Dumplings).
 * 
 * Äquivalenzklassen (progressive Punktevergabe):
 * 1. 1 Teigtasche → 1 Punkt
 * 2. 2 Teigtaschen → 3 Punkte
 * 3. 3 Teigtaschen → 6 Punkte
 * 4. 4 Teigtaschen → 10 Punkte
 * 5. 5+ Teigtaschen → 15 Punkte (Maximum)
 * 6. Null-Spieler → Exception
 */
public class TeigtascheTest {
    
    @Test
    public void testEineTeigtascheBringt1Punkt() {
        Spieler spieler = new Spieler("Test");
        Teigtasche teigtasche = new Teigtasche();
        spieler.karteAusspielen(teigtasche);
        
        assertEquals(1, teigtasche.berechnePunkte(spieler));
    }
    
    @Test
    public void testZweiTeigtaschenBringen3Punkte() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Teigtasche());
        spieler.karteAusspielen(new Teigtasche());
        
        assertEquals(3, new Teigtasche().berechnePunkte(spieler));
    }
    
    @Test
    public void testDreiTeigtaschenBringen6Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 3; i++) {
            spieler.karteAusspielen(new Teigtasche());
        }
        
        assertEquals(6, new Teigtasche().berechnePunkte(spieler));
    }
    
    @Test
    public void testVierTeigtaschenBringen10Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 4; i++) {
            spieler.karteAusspielen(new Teigtasche());
        }
        
        assertEquals(10, new Teigtasche().berechnePunkte(spieler));
    }
    
    @Test
    public void testFuenfTeigtaschenBringen15Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 5; i++) {
            spieler.karteAusspielen(new Teigtasche());
        }
        
        assertEquals(15, new Teigtasche().berechnePunkte(spieler));
    }
    
    @Test
    public void testSechsTeigtaschenBringenAuch15Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 6; i++) {
            spieler.karteAusspielen(new Teigtasche());
        }
        
        // Maximum bleibt bei 15
        assertEquals(15, new Teigtasche().berechnePunkte(spieler));
    }
    
    @Test
    public void testZehnTeigtaschenBringenAuch15Punkte() {
        Spieler spieler = new Spieler("Test");
        for (int i = 0; i < 10; i++) {
            spieler.karteAusspielen(new Teigtasche());
        }
        
        // Maximum bleibt bei 15
        assertEquals(15, new Teigtasche().berechnePunkte(spieler));
    }
    
    @Test
    public void testTeigtascheTypIstKorrekt() {
        Teigtasche teigtasche = new Teigtasche();
        assertEquals(KartenTyp.TEIGTASCHE, teigtasche.getTyp());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testBerechnePunkteMitNullSpieler() {
        Teigtasche teigtasche = new Teigtasche();
        teigtasche.berechnePunkte(null);
    }
    
    @Test
    public void testKeineTeigtaschenBringen0Punkte() {
        Spieler spieler = new Spieler("Test");
        Teigtasche teigtasche = new Teigtasche();
        
        // Spieler hat keine Teigtaschen ausgespielt
        assertEquals(0, teigtasche.berechnePunkte(spieler));
    }
    
    @Test
    public void testTeigtaschenProgression() {
    Spieler s = new Spieler("Test");
    
    // 1 Teigtasche = 1 Punkt
    s.karteAusspielen(new Teigtasche());
    assertEquals(1, PunkteBerechnung.berechneTeigtaschenPunkte(s));
    
    // 2 Teigtaschen = 3 Punkte
    s.karteAusspielen(new Teigtasche());
    assertEquals(3, PunkteBerechnung.berechneTeigtaschenPunkte(s));
    
    // 3 Teigtaschen = 6 Punkte
    s.karteAusspielen(new Teigtasche());
    assertEquals(6, PunkteBerechnung.berechneTeigtaschenPunkte(s));
    
    // 4 Teigtaschen = 10 Punkte
    s.karteAusspielen(new Teigtasche());
    assertEquals(10, PunkteBerechnung.berechneTeigtaschenPunkte(s));
    
    // 5+ Teigtaschen = 15 Punkte
    s.karteAusspielen(new Teigtasche());
    assertEquals(15, PunkteBerechnung.berechneTeigtaschenPunkte(s));
    }
}