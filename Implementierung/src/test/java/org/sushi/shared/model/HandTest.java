package org.sushi.shared.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sushi.shared.model.karten.Maki;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

class HandTest {

    private Hand hand;

    @BeforeEach
    void setUp() {
        hand = new Hand();
    }

    @Test
    void testNeueHandIstLeer() {
        assertEquals(0, hand.getAnzahlKarten());
        assertTrue(hand.isEmpty());
    }

    @Test
    void testKarteHinzufuegen() {
        Karte karte = new Maki(2);
        hand.karteHinzufuegen(karte);
        assertEquals(1, hand.getAnzahlKarten());
        assertFalse(hand.isEmpty());
    }

    @Test
    void testKartenHinzufuegenList() {
        hand.kartenHinzufuegen(Arrays.asList(new Maki(1), new Maki(2), new Maki(3)));
        assertEquals(3, hand.getAnzahlKarten());
    }

    @Test
    void testKarteEntfernen() {
        Karte karte = new Maki(2);
        hand.karteHinzufuegen(karte);
        boolean removed = hand.karteEntfernen(karte);
        assertTrue(removed);
        assertEquals(0, hand.getAnzahlKarten());
    }

    @Test
    void testKarteEntfernenByName() {
        hand.karteHinzufuegen(new Maki(1));
        hand.karteHinzufuegen(new Maki(2));
        Karte removed = hand.karteEntfernen("Maki (2 Rollen)");
        assertNotNull(removed);
        assertEquals(1, hand.getAnzahlKarten());
    }

    @Test
    void testKarteEntfernenByNameNotFound() {
        hand.karteHinzufuegen(new Maki(1));
        Karte removed = hand.karteEntfernen("NonExistent");
        assertNull(removed);
        assertEquals(1, hand.getAnzahlKarten());
    }

    @Test
    void testEnthaeltKarte() {
        Karte karte = new Maki(2);
        hand.karteHinzufuegen(karte);
        assertTrue(hand.enthaeltKarte(karte));
        assertFalse(hand.enthaeltKarte(new Maki(3)));
    }

    @Test
    void testEnthaeltKarteByName() {
        hand.karteHinzufuegen(new Maki(2));
        assertTrue(hand.enthaeltKarte("Maki (2 Rollen)"));
        assertFalse(hand.enthaeltKarte("Maki (3 Rollen)"));
    }

    @Test
    void testGetKarten() {
        hand.karteHinzufuegen(new Maki(1));
        hand.karteHinzufuegen(new Maki(2));
        var karten = hand.getKarten();
        assertEquals(2, karten.size());
        // La liste retournée doit être une copie
        karten.clear();
        assertEquals(2, hand.getAnzahlKarten());
    }

    @Test
    void testClear() {
        hand.karteHinzufuegen(new Maki(1));
        hand.karteHinzufuegen(new Maki(2));
        hand.clear();
        assertEquals(0, hand.getAnzahlKarten());
        assertTrue(hand.isEmpty());
    }

    @Test
    void testToString() {
        hand.karteHinzufuegen(new Maki(1));
        String str = hand.toString();
        assertNotNull(str);
        assertTrue(str.contains("1"));
    }

    @Test
    void testConstructorWithList() {
        Hand hand2 = new Hand(Arrays.asList(new Maki(1), new Maki(2)));
        assertEquals(2, hand2.getAnzahlKarten());
    }

    @Test
    void testConstructorWithNullList() {
        Hand hand2 = new Hand(null);
        assertNotNull(hand2);
        assertEquals(0, hand2.getAnzahlKarten());
    }

    @Test
    void testKarteEntfernenNull() {
        assertThrows(IllegalArgumentException.class, () -> hand.karteEntfernen((Karte) null));
    }

    @Test
    void testKarteEntfernenByNameNull() {
        Karte removed = hand.karteEntfernen((String) null);
        assertNull(removed);
    }

    @Test
    void testKarteHinzufuegenNull() {
        assertThrows(IllegalArgumentException.class, () -> hand.karteHinzufuegen(null));
    }
}
