package org.sushi.shared.model;

import org.junit.jupiter.api.Test;
import org.sushi.shared.model.karten.Maki;
import static org.junit.jupiter.api.Assertions.*;

class HandTest {
    @Test
    void testConstructor() {
        Hand hand = new Hand();
        assertNotNull(hand);
        assertEquals(0, hand.getAnzahlKarten());
    }

    @Test
    void testKarteHinzufuegen() {
        Hand hand = new Hand();
        hand.karteHinzufuegen(new Maki(2));
        assertEquals(1, hand.getAnzahlKarten());
    }

    @Test
    void testKarteEntfernen() {
        Hand hand = new Hand();
        Karte karte = new Maki(2);
        hand.karteHinzufuegen(karte);
        hand.karteEntfernen(karte);
        assertEquals(0, hand.getAnzahlKarten());
    }
}
