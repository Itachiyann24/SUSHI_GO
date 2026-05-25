package org.sushi.server.logic;

import org.junit.Before;
import org.junit.Test;
import org.sushi.shared.model.Runde;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.Spiel;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Tests für RundenVerwaltung.
 * 
 * Äquivalenzklassen:
 * 1. Spiel hat 3 Runden
 * 2. Nach jeder Runde: Punkte berechnen
 * 3. Nach Runde 3: Pudding-Bonus
 * 4. Runde wechseln nach allen Karten gespielt
 */
public class RundenVerwaltungTest {
    
    private RundenVerwaltung verwaltung;
    private List<Spieler> spieler;
    
    @Before
    public void setUp() {
        spieler = Arrays.asList(
            new Spieler("Spieler1"),
            new Spieler("Spieler2"),
            new Spieler("Spieler3")
        );
        verwaltung = new RundenVerwaltung(spieler);
    }
    
    @Test
    public void testSpielStartetMitRunde1() {
        assertEquals(1, verwaltung.getAktuelleRundenNummer());
    }
    
    @Test
    public void testRundeWechseltNachAllenKarten() {
        verwaltung.starteRunde(1);
        
        // Simuliere alle Züge für 3 Spieler mit 9 Karten
        for (int i = 0; i < 9; i++) {
            verwaltung.spieleZug();
        }
        
        assertTrue(verwaltung.istRundeBeendet());
    }
    
    @Test
    public void testPunkteWerdenNachRundeBerechnet() {
        verwaltung.starteRunde(1);
        
        // Spieler spielen Karten
        spieler.get(0).karteAusspielen(new Maki(3));
        spieler.get(1).karteAusspielen(new Maki(2));
        spieler.get(2).karteAusspielen(new Maki(1));
        
        verwaltung.beendeRunde();
        
        // Spieler1 sollte 6 Punkte haben (meiste Maki)
        assertEquals(6, spieler.get(0).getPunkte());
    }
    
    @Test
    public void testNaechsteRundeStartetNachBeendigung() {
        verwaltung.starteRunde(1);
        verwaltung.beendeRunde();
        
        assertEquals(2, verwaltung.getAktuelleRundenNummer());
    }
    
    @Test
    public void testSpielEndetNachRunde3() {
        verwaltung.starteRunde(1);
        verwaltung.beendeRunde();
        
        verwaltung.starteRunde(2);
        verwaltung.beendeRunde();
        
        verwaltung.starteRunde(3);
        verwaltung.beendeRunde();
        
        assertTrue(verwaltung.istSpielBeendet());
    }
    
    @Test
    public void testPuddingBonusNachRunde3() {
        // Spieler sammeln Pudding über 3 Runden
        spieler.get(0).karteAusspielen(new Pudding());
        spieler.get(0).karteAusspielen(new Pudding());
        spieler.get(0).karteAusspielen(new Pudding()); // 3 Pudding
        
        spieler.get(1).karteAusspielen(new Pudding()); // 1 Pudding
        
        // Spieler2 hat keine Pudding (0)
        
        verwaltung.starteRunde(1);
        verwaltung.beendeRunde();
        verwaltung.starteRunde(2);
        verwaltung.beendeRunde();
        verwaltung.starteRunde(3);
        verwaltung.beendeRunde();
        
        verwaltung.berechnePuddingBonus();
        
        // Spieler0: +6 (meiste)
        // Spieler2: -6 (wenigste)
        assertTrue(spieler.get(0).getPunkte() >= 6);
        assertTrue(spieler.get(2).getPunkte() <= -6);
    }
    
    @Test(expected = IllegalStateException.class)
    public void testRunde4KannNichtGestartetWerden() {
        verwaltung.starteRunde(1);
        verwaltung.beendeRunde();
        verwaltung.starteRunde(2);
        verwaltung.beendeRunde();
        verwaltung.starteRunde(3);
        verwaltung.beendeRunde();
        
        // Runde 4 existiert nicht
        verwaltung.starteRunde(4);
    }

    @Test
    public void testStaebchenErlaubtZweiKartenUndGehtZurueckAufDieHand() {
        Spieler spieler = new Spieler("S1");
        
        spieler.getAuslage().karteHinzufuegen(new Staebchen());
        
        Hand hand = new Hand();
        hand.karteHinzufuegen(new Maki(2));
        hand.karteHinzufuegen(new Tempura());
        spieler.setHand(hand);
        
        RundenVerwaltung.spieleMitStaebchen(spieler, new Maki(2), new Tempura());
        
        assertEquals(2, spieler.getAuslage().getGespielteKarten().size());
        
        assertFalse(spieler.getAuslage().hatKarte(KartenTyp.STAEBCHEN));
        
        assertTrue(spieler.getHand().hatKarte(KartenTyp.STAEBCHEN));
    }

    @Test
    public void testAmRundenEndeWerdenKartenGeloeschtAusserPudding() {
        Spieler spieler = new Spieler("S1");
        spieler.getAuslage().karteHinzufuegen(new Maki(2));
        spieler.getAuslage().karteHinzufuegen(new Tempura());
        spieler.getAuslage().karteHinzufuegen(new Pudding());
        
        
        RundenVerwaltung.beendeRundeUndRaeumeAuf(spieler);
        
        
        assertEquals("Nur der Pudding darf auf dem Tisch bleiben", 1, spieler.getAuslage().getGespielteKarten().size());
        assertEquals(KartenTyp.PUDDING, spieler.getAuslage().getGespielteKarten().get(0).getTyp());
    }
}