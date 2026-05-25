package org.sushi.server.logic;

import org.junit.Test;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.karten.*;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Tests für PunkteBerechnung.
 * 
 * Äquivalenzklassen für Maki:
 * 1. Eindeutiger 1. Platz → 6 Punkte
 * 2. Gleichstand 1. Platz (2 Spieler) → je 3 Punkte
 * 3. Gleichstand 1. Platz (3 Spieler) → je 2 Punkte
 * 4. Eindeutiger 2. Platz → 3 Punkte
 * 5. Keine Maki → 0 Punkte
 */
public class PunkteBerechnungTest {
    
    @Test
    public void testMakiEindeutigerGewinner() {
        Spieler s1 = erstelleSpielerMitMaki("S1", 5);
        Spieler s2 = erstelleSpielerMitMaki("S2", 3);
        Spieler s3 = erstelleSpielerMitMaki("S3", 1);
        
        List<Spieler> alle = Arrays.asList(s1, s2, s3);
        
        assertEquals(6, PunkteBerechnung.berechneMakiPunkte(s1, alle));
        assertEquals(3, PunkteBerechnung.berechneMakiPunkte(s2, alle));
        assertEquals(0, PunkteBerechnung.berechneMakiPunkte(s3, alle));
    }
    
    @Test
    public void testMakiGleichstand1Platz() {
        Spieler s1 = erstelleSpielerMitMaki("S1", 4);
        Spieler s2 = erstelleSpielerMitMaki("S2", 4);
        Spieler s3 = erstelleSpielerMitMaki("S3", 2);
        
        List<Spieler> alle = Arrays.asList(s1, s2, s3);
        
        // 6 / 2 = 3 Punkte pro Spieler
        assertEquals(3, PunkteBerechnung.berechneMakiPunkte(s1, alle));
        assertEquals(3, PunkteBerechnung.berechneMakiPunkte(s2, alle));
        assertEquals(0, PunkteBerechnung.berechneMakiPunkte(s3, alle)); // Kein 2. Platz
    }
    
    @Test
    public void testMaki3WegGleichstand() {
        Spieler s1 = erstelleSpielerMitMaki("S1", 3);
        Spieler s2 = erstelleSpielerMitMaki("S2", 3);
        Spieler s3 = erstelleSpielerMitMaki("S3", 3);
        
        List<Spieler> alle = Arrays.asList(s1, s2, s3);
        
        // 6 / 3 = 2 Punkte pro Spieler
        assertEquals(2, PunkteBerechnung.berechneMakiPunkte(s1, alle));
        assertEquals(2, PunkteBerechnung.berechneMakiPunkte(s2, alle));
        assertEquals(2, PunkteBerechnung.berechneMakiPunkte(s3, alle));
    }
    
    @Test
    public void testWasabiNigiriKombo() {
        Spieler s = new Spieler("Test");
        s.karteAusspielen(new Wasabi());
        s.karteAusspielen(new Nigiri(NigiriTyp.THUNFISCH)); // 3 Punkte
        
        // Wasabi verdreifacht: 3 * 3 = 9
        assertEquals(9, PunkteBerechnung.berechneNigiriPunkte(s));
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
    
    // Helper
    private Spieler erstelleSpielerMitMaki(String name, int rollen) {
        Spieler s = new Spieler(name);
        s.karteAusspielen(new Maki(rollen));
        return s;
    }
}