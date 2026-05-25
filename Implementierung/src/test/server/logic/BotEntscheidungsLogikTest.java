package org.sushi.server.logic;

import org.junit.Test;
import org.sushi.shared.enums.BotTyp;
import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Hand;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.karten.Maki;
import org.sushi.shared.model.karten.Staebchen;
import org.sushi.shared.model.karten.Tempura;

import static org.junit.Assert.*;

/**
 * Tests fuer die Bot-Entscheidungslogik.
 * 
 * Aequivalenzklassen:
 * 1. Einfacher Bot: Waehlt irgendeine gueltige Karte aus der Hand.
 * 2. Komplexer Bot (Prioritaeten): Waehlt die Karte nach festen Regeln (z.B. Staebchen zuerst).
 * 3. Leere Hand: Darf nicht verarbeitet werden (Exception).
 */
public class BotEntscheidungsLogikTest {

    /**
     * Testet, ob der einfache Bot (EINFACH) eine Karte auswaehlt.
     */
    @Test
    public void testEinfacherBotWaehltGueltigeKarte() {
        Hand hand = new Hand();
        Karte maki = new Maki(2);
        hand.karteHinzufuegen(maki);
        
        // Aktion
        Karte gewaehlteKarte = BotEntscheidungsLogik.waehleKarte(hand, BotTyp.EINFACH);
        
        // Pruefung
        assertNotNull("Der einfache Bot muss eine Karte waehlen", gewaehlteKarte);
        assertEquals("Die gewaehlte Karte muss das Maki sein", KartenTyp.MAKI, gewaehlteKarte.getTyp());
    }

    /**
     * Testet, ob der komplexe Bot (KOMPLEX) die Prioritaetsregel einhaelt.
     * Laut Pflichtenheft hat das Staebchen die hoechste Prioritaet.
     */

    
    @Test
    public void testKomplexerBotPriorisiertStaebchen() {
        Hand hand = new Hand();
        hand.karteHinzufuegen(new Tempura());
        hand.karteHinzufuegen(new Staebchen()); // Sollte vom Bot priorisiert werden
        hand.karteHinzufuegen(new Maki(1));
        
        // Aktion
        Karte gewaehlteKarte = BotEntscheidungsLogik.waehleKarte(hand, BotTyp.KOMPLEX);
        
        // Pruefung
        assertNotNull("Der komplexe Bot muss eine Karte waehlen", gewaehlteKarte);
        assertEquals("Der komplexe Bot MUSS das Staebchen priorisieren", KartenTyp.STAEBCHEN, gewaehlteKarte.getTyp());
    }

    /**
     * Testet das Verhalten bei einer leeren Hand (Fehlerfall).
     */

    
    @Test(expected = IllegalArgumentException.class)
    public void testBotMitLeererHandWirftException() {
        Hand leereHand = new Hand();
        
        // Dies sollte eine IllegalArgumentException werfen
        BotEntscheidungsLogik.waehleKarte(leereHand, BotTyp.EINFACH);
    }
}