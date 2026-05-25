package org.sushi.shared.model;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests für Spiel-Klasse.
 * 
 * Äquivalenzklassen:
 * 1. Spieleranzahl 2-5 → gültig
 * 2. Spieleranzahl < 2 oder > 5 → ungültig
 * 3. Karten werden verteilt
 * 4. Spiel hat 3 Runden
 */
public class SpielTest {
    
    private Spiel spiel;
    
    @Before
    public void setUp() {
        spiel = new Spiel();
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testSpielMit1Spieler() {
        spiel.starten(1);
    }
    
    @Test
    public void testSpielMit2Spielern() {
        spiel.starten(2);
        assertEquals(2, spiel.getAnzahlSpieler());
    }
    
    @Test
    public void testSpielMit3Spielern() {
        spiel.starten(3);
        assertEquals(3, spiel.getAnzahlSpieler());
    }
    
    @Test
    public void testSpielMit4Spielern() {
        spiel.starten(4);
        assertEquals(4, spiel.getAnzahlSpieler());
    }
    
    @Test
    public void testSpielMit5Spielern() {
        spiel.starten(5);
        assertEquals(5, spiel.getAnzahlSpieler());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testSpielMit6Spielern() {
        spiel.starten(6);
    }
    
    @Test
    public void testKartenVerteilungMit2Spielern() {
        spiel.starten(2);
        
        // Jeder Spieler sollte 10 Karten haben
        for (Spieler s : spiel.getSpieler()) {
            assertEquals(10, s.getHand().getAnzahlKarten());
        }
    }
    
    @Test
    public void testKartenVerteilungMit3Spielern() {
        spiel.starten(3);
        
        // Jeder Spieler sollte 9 Karten haben
        for (Spieler s : spiel.getSpieler()) {
            assertEquals(9, s.getHand().getAnzahlKarten());
        }
    }
    
    @Test
    public void testKartenVerteilungMit4Spielern() {
        spiel.starten(4);
        
        // Jeder Spieler sollte 8 Karten haben
        for (Spieler s : spiel.getSpieler()) {
            assertEquals(8, s.getHand().getAnzahlKarten());
        }
    }
    
    @Test
    public void testKartenVerteilungMit5Spielern() {
        spiel.starten(5);
        
        // Jeder Spieler sollte 7 Karten haben
        for (Spieler s : spiel.getSpieler()) {
            assertEquals(7, s.getHand().getAnzahlKarten());
        }
    }
    
    @Test
    public void testSpielHat3Runden() {
        spiel.starten(3);
        assertEquals(3, spiel.getMaxRunden());
    }
    
    @Test
    public void testSpielStartetBeiRunde1() {
        spiel.starten(3);
        assertEquals(1, spiel.getAktuelleRunde());
    }
    
    @Test
    public void testSpielIstNichtBeendetNachStart() {
        spiel.starten(3);
        assertFalse(spiel.istBeendet());
    }
}