package org.sushi.shared.model.karten;

import org.junit.Test;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Hand;
import static org.junit.Assert.*;

/**
 * Tests für Stäbchen-Karte (Chopsticks).
 * 
 * Äquivalenzklassen:
 * 1. Stäbchen in Auslage → kann aktiviert werden
 * 2. Stäbchen aktiviert → Spieler wählt 2 Karten
 * 3. Stäbchen zurück in Hand nach Nutzung
 * 4. Stäbchen bringt keine Punkte
 */
public class StaebchenTest {
    
    @Test
    public void testStaebchenBringenKeinePunkte() {
        Spieler spieler = new Spieler("Test");
        Staebchen staebchen = new Staebchen();
        spieler.karteAusspielen(staebchen);
        
        assertEquals(0, staebchen.berechnePunkte(spieler));
    }
    
    @Test
    public void testStaebchenKannAktiviertWerden() {
        Spieler spieler = new Spieler("Test");
        Staebchen staebchen = new Staebchen();
        spieler.karteAusspielen(staebchen);
        
        assertTrue(staebchen.kannAktiviertWerden());
    }
    
    @Test
    public void testStaebchenErlaubtZweiKartenWahl() {
        Spieler spieler = new Spieler("Test");
        Hand hand = new Hand();
        hand.karteHinzufuegen(new Maki(1));
        hand.karteHinzufuegen(new Maki(2));
        hand.karteHinzufuegen(new Tempura());
        spieler.setHand(hand);
        
        Staebchen staebchen = new Staebchen();
        spieler.karteAusspielen(staebchen);
        
        // Aktivieren erlaubt 2 Karten zu wählen
        assertTrue(spieler.kannZweiKartenWaehlen());
    }
    
    @Test
    public void testStaebchenKehrtZurueckInHand() {
        Spieler spieler = new Spieler("Test");
        Hand hand = new Hand();
        hand.karteHinzufuegen(new Maki(1));
        hand.karteHinzufuegen(new Maki(2));
        spieler.setHand(hand);
        
        Staebchen staebchen = new Staebchen();
        spieler.karteAusspielen(staebchen);
        
        int handGroesseVorher = spieler.getHand().getAnzahlKarten();
        
        // Spieler nutzt Stäbchen
        spieler.aktiviereStaebchen(staebchen);
        spieler.waehleZweiKarten(new Maki(1), new Maki(2));
        
        // Stäbchen sollte zurück in Hand sein
        assertTrue(spieler.getHand().enthaelt(staebchen));
    }
    
    @Test
    public void testStaebchenTypIstKorrekt() {
        Staebchen staebchen = new Staebchen();
        assertEquals(KartenTyp.STAEBCHEN, staebchen.getTyp());
    }
    
    @Test(expected = IllegalStateException.class)
    public void testStaebchenOhneGenugKartenInHand() {
        Spieler spieler = new Spieler("Test");
        Hand hand = new Hand();
        hand.karteHinzufuegen(new Maki(1)); // Nur 1 Karte
        spieler.setHand(hand);
        
        Staebchen staebchen = new Staebchen();
        spieler.aktiviereStaebchen(staebchen);
        // Exception: Nicht genug Karten in Hand
    }
}