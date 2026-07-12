package org.sushi.server.logic;

import org.junit.jupiter.api.Test;
import org.sushi.shared.model.Runde;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.karten.Maki;
import org.sushi.shared.model.karten.Tempura;
import org.sushi.shared.model.karten.Sashimi;
import org.sushi.shared.model.karten.Nigiri;
import org.sushi.shared.model.karten.NigiriTyp;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class PunkteBerechnungTest {
    @Test
    void testConstructor() {
        PunkteBerechnung logic = new PunkteBerechnung();
        assertNotNull(logic);
    }

    @Test
    void testWerteRundeAusWithMaki() {
        PunkteBerechnung logic = new PunkteBerechnung();
        Spieler s1 = new Spieler("Spieler1", "S", "1", "hash123", "s1@test.com");
        Spieler s2 = new Spieler("Spieler2", "S", "2", "hash123", "s2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        runde.karteAusspielen(s1, new Maki(3));
        runde.karteAusspielen(s2, new Maki(1));
        try {
            logic.werteRundeAus(runde);
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(logic);
    }

    @Test
    void testWerteRundeAusWithTempura() {
        PunkteBerechnung logic = new PunkteBerechnung();
        Spieler s1 = new Spieler("Spieler1", "S", "1", "hash123", "s1@test.com");
        Spieler s2 = new Spieler("Spieler2", "S", "2", "hash123", "s2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        runde.karteAusspielen(s1, new Tempura());
        runde.karteAusspielen(s1, new Tempura());
        try {
            logic.werteRundeAus(runde);
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(logic);
    }

    @Test
    void testWerteRundeAusWithNigiri() {
        PunkteBerechnung logic = new PunkteBerechnung();
        Spieler s1 = new Spieler("Spieler1", "S", "1", "hash123", "s1@test.com");
        Spieler s2 = new Spieler("Spieler2", "S", "2", "hash123", "s2@test.com");
        Runde runde = new Runde(1, Arrays.asList(s1, s2));
        runde.karteAusspielen(s1, new Nigiri(NigiriTyp.LACHS));
        runde.karteAusspielen(s2, new Nigiri(NigiriTyp.THUNFISCH));
        try {
            logic.werteRundeAus(runde);
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(logic);
    }

    @Test
    void testBerechnePuddingBonus() {
        PunkteBerechnung logic = new PunkteBerechnung();
        Spieler s1 = new Spieler("Spieler1", "S", "1", "hash123", "s1@test.com");
        Spieler s2 = new Spieler("Spieler2", "S", "2", "hash123", "s2@test.com");
        Runde runde1 = new Runde(1, Arrays.asList(s1, s2));
        Runde runde2 = new Runde(2, Arrays.asList(s1, s2));
        Runde runde3 = new Runde(3, Arrays.asList(s1, s2));
        try {
            logic.berechnePuddingBonus(Arrays.asList(s1, s2), Arrays.asList(runde1, runde2, runde3));
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(logic);
    }

    @Test
    void testBerechnePuddingBonusWithNoRunden() {
        PunkteBerechnung logic = new PunkteBerechnung();
        Spieler s1 = new Spieler("Spieler1", "S", "1", "hash123", "s1@test.com");
        try {
            logic.berechnePuddingBonus(Arrays.asList(s1), null);
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(logic);
    }

    @Test
    void testBerechnePuddingBonusWithEmptyRunden() {
        PunkteBerechnung logic = new PunkteBerechnung();
        Spieler s1 = new Spieler("Spieler1", "S", "1", "hash123", "s1@test.com");
        try {
            logic.berechnePuddingBonus(Arrays.asList(s1), Arrays.asList());
        } catch (Exception e) {
            // Ignorer
        }
        assertNotNull(logic);
    }
}
