package org.sushi.shared.model;

import org.junit.Before;
import org.junit.Test;
import org.sushi.shared.model.karten.*;
import static org.junit.Assert.*;

/**
 * Tests für Auslage-Klasse.
 * 
 * Äquivalenzklassen:
 * 1. Leere Auslage → 0 Karten
 * 2. Karte hinzufügen → Anzahl steigt
 * 3. Alle Karten abrufbar
 * 4. Karten nach Typ filtern
 */
public class AuslageTest {
    
    private Auslage auslage;
    
    @Before
    public void setUp() {
        auslage = new Auslage();
    }
    
    @Test
    public void testNeueAuslageIstLeer() {
        assertEquals(0, auslage.getAnzahlKarten());
    }
    
    @Test
    public void testKarteHinzufuegen() {
        auslage.karteHinzufuegen(new Maki(2));
        assertEquals(1, auslage.getAnzahlKarten());
    }
    
    @Test
    public void testMehrereKartenHinzufuegen() {
        auslage.karteHinzufuegen(new Maki(1));
        auslage.karteHinzufuegen(new Tempura());
        auslage.karteHinzufuegen(new Sashimi());
        
        assertEquals(3, auslage.getAnzahlKarten());
    }
    
    @Test
    public void testKartenNachTypFiltern() {
        auslage.karteHinzufuegen(new Maki(1));
        auslage.karteHinzufuegen(new Maki(2));
        auslage.karteHinzufuegen(new Tempura());
        
        assertEquals(2, auslage.getKartenNachTyp(KartenTyp.MAKI).size());
        assertEquals(1, auslage.getKartenNachTyp(KartenTyp.TEMPURA).size());
    }
    
    @Test
    public void testAlleKartenAbrufen() {
        Karte karte1 = new Maki(1);
        Karte karte2 = new Tempura();
        
        auslage.karteHinzufuegen(karte1);
        auslage.karteHinzufuegen(karte2);
        
        assertTrue(auslage.getAlleKarten().contains(karte1));
        assertTrue(auslage.getAlleKarten().contains(karte2));
    }
    
    @Test(expected = IllegalArgumentException.class)
    public void testNullKarteHinzufuegen() {
        auslage.karteHinzufuegen(null);
    }
}