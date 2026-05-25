package org.sushi.server.logic;

import org.junit.Before;
import org.junit.Test;
import org.sushi.shared.model.Hand;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.karten.Maki;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Tests für Kartenweitergabe.
 * 
 * Äquivalenzklassen:
 * 1. Karten werden nach links weitergegeben
 * 2. Letzter Spieler gibt an ersten weiter (Rotation)
 * 3. Alle Spieler erhalten neue Hand
 * 4. Anzahl Karten bleibt gleich
 */
public class KartenweitergabeTest {
    
    private Kartenweitergabe weitergabe;
    private List<Spieler> spieler;
    
    @Before
    public void setUp() {
        spieler = Arrays.asList(
            new Spieler("S1"),
            new Spieler("S2"),
            new Spieler("S3")
        );
        weitergabe = new Kartenweitergabe();
    }
    
    @Test
    public void testKartenWerdenNachLinksWeitergegeben() {
        // Erstelle eindeutige Hände
        Hand hand1 = new Hand();
        hand1.karteHinzufuegen(new Maki(1));
        spieler.get(0).setHand(hand1);
        
        Hand hand2 = new Hand();
        hand2.karteHinzufuegen(new Maki(2));
        spieler.get(1).setHand(hand2);
        
        Hand hand3 = new Hand();
        hand3.karteHinzufuegen(new Maki(3));
        spieler.get(2).setHand(hand3);
        
        weitergabe.gebeKartenWeiter(spieler);
        
        // S2 sollte jetzt hand1 haben
        assertEquals(hand1, spieler.get(1).getHand());
        // S3 sollte hand2 haben
        assertEquals(hand2, spieler.get(2).getHand());
        // S1 sollte hand3 haben (Rotation)
        assertEquals(hand3, spieler.get(0).getHand());
    }
    
    @Test
    public void testAnzahlKartenBleibtGleich() {
        for (Spieler s : spieler) {
            Hand hand = new Hand();
            hand.karteHinzufuegen(new Maki(1));
            hand.karteHinzufuegen(new Maki(2));
            hand.karteHinzufuegen(new Maki(3));
            s.setHand(hand);
        }
        
        weitergabe.gebeKartenWeiter(spieler);
        
        for (Spieler s : spieler) {
            assertEquals(3, s.getHand().getAnzahlKarten());
        }
    }
    
    @Test
    public void testWeitergabeMit2Spielern() {
        List<Spieler> zweiSpieler = Arrays.asList(
            new Spieler("S1"),
            new Spieler("S2")
        );
        
        Hand hand1 = new Hand();
        hand1.karteHinzufuegen(new Maki(1));
        zweiSpieler.get(0).setHand(hand1);
        
        Hand hand2 = new Hand();
        hand2.karteHinzufuegen(new Maki(2));
        zweiSpieler.get(1).setHand(hand2);
        
        weitergabe.gebeKartenWeiter(zweiSpieler);
        
        // Hände sollten getauscht sein
        assertEquals(hand1, zweiSpieler.get(1).getHand());
        assertEquals(hand2, zweiSpieler.get(0).getHand());
    }
    
    @Test
    public void testWeitergabeMit5Spielern() {
        List<Spieler> fuenfSpieler = Arrays.asList(
            new Spieler("S1"),
            new Spieler("S2"),
            new Spieler("S3"),
            new Spieler("S4"),
            new Spieler("S5")
        );
        
        Hand originalHand0 = new Hand();
        originalHand0.karteHinzufuegen(new Maki(1));
        fuenfSpieler.get(0).setHand(originalHand0);
        
        for (int i = 1; i < 5; i++) {
            Hand hand = new Hand();
            hand.karteHinzufuegen(new Maki(i + 1));
            fuenfSpieler.get(i).setHand(hand);
        }
        
        weitergabe.gebeKartenWeiter(fuenfSpieler);
        
        // S1 sollte jetzt die Hand von S5 haben
        assertNotEquals(originalHand0, fuenfSpieler.get(0).getHand());
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testWeitergabeMitWenigerAls2Spielern() {
        List<Spieler> einSpieler = Arrays.asList(new Spieler("S1"));
        weitergabe.gebeKartenWeiter(einSpieler);
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testWeitergabeMitNullListe() {
        weitergabe.gebeKartenWeiter(null);
    }
}