package org.sushi.shared.model.karten;

import org.junit.Test;
import org.sushi.shared.model.Spieler;
import static org.junit.Assert.*;

/**
 * Tests für Pudding-Karte.
 * 
 * Äquivalenzklassen:
 * 1. Pudding wird über 3 Runden gesammelt
 * 2. Meiste Puddings am Ende → +6 Punkte
 * 3. Wenigste Puddings → -6 Punkte (nur bei 3+ Spielern)
 * 4. Gleichstand → Punkte geteilt
 */
public class PuddingTest {
    
    @Test
    public void testPuddingWirdGesammelt() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Pudding());
        
        assertEquals(1, spieler.getAnzahlPudding());
    }
    
    @Test
    public void testMehrerePuddingsWerdenGesammelt() {
        Spieler spieler = new Spieler("Test");
        spieler.karteAusspielen(new Pudding());
        spieler.karteAusspielen(new Pudding());
        spieler.karteAusspielen(new Pudding());
        
        assertEquals(3, spieler.getAnzahlPudding());
    }
    
    @Test
    public void testPuddingBringtWaehrendRundeKeinePunkte() {
        Spieler spieler = new Spieler("Test");
        Pudding pudding = new Pudding();
        spieler.karteAusspielen(pudding);
        
        // Punkte werden erst am Spielende berechnet
        assertEquals(0, pudding.berechnePunkte(spieler));
    }
    
    @Test
    public void testPuddingTypIstKorrekt() {
        Pudding pudding = new Pudding();
        assertEquals(KartenTyp.PUDDING, pudding.getTyp());
    }
}