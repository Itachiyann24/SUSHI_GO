package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.karten.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class HandTest {

    private Hand hand;

    @BeforeEach
    void setUp() {
        hand = new Hand();
    }

    @Test
    void testConstructor_Empty() {
        assertNotNull(hand);
        assertTrue(hand.isEmpty());
        assertEquals(0, hand.getAnzahlKarten());
    }

    @Test
    void testKarteHinzufuegen() {
        hand.karteHinzufuegen(new Maki(1));
        assertEquals(1, hand.getAnzahlKarten());
    }

    @Test
    void testKartenHinzufuegen() {
        hand.kartenHinzufuegen(Arrays.asList(new Maki(1), new Maki(2)));
        assertEquals(2, hand.getAnzahlKarten());
    }

    @Test
    void testKarteEntfernen() {
        Karte karte = new Maki(1);
        hand.karteHinzufuegen(karte);
        boolean result = hand.karteEntfernen(karte);
        assertTrue(result);
        assertEquals(0, hand.getAnzahlKarten());
    }

    @Test
    void testKarteEntfernen_ByName() {
        hand.karteHinzufuegen(new Maki(1));
        hand.karteHinzufuegen(new Maki(2));
        Karte removed = hand.karteEntfernen("Maki (1 Rollen)");
        assertNotNull(removed);
        assertEquals(1, hand.getAnzahlKarten());
    }

    @Test
    void testEnthaeltKarte() {
        Karte karte = new Maki(1);
        hand.karteHinzufuegen(karte);
        assertTrue(hand.enthaeltKarte(karte));
        assertTrue(hand.enthaeltKarte("Maki (1 Rollen)"));
        assertFalse(hand.enthaeltKarte("Inexistant"));
    }

    @Test
    void testClear() {
        hand.karteHinzufuegen(new Maki(1));
        hand.karteHinzufuegen(new Maki(2));
        hand.clear();
        assertTrue(hand.isEmpty());
    }
}
