package org.sushi.shared.model;

import org.junit.Before;
import org.junit.Test;
import org.sushi.shared.model.karten.Maki;

import static org.junit.Assert.*;

public class HandTest {

    private Hand hand;

    @Before
    public void setUp() {
        hand = new Hand();
    }

    @Test
    public void testNeueHandIstLeer() {
        assertEquals(0, hand.getAnzahlKarten());
    }

    @Test
    public void testKarteHinzufuegen() {
        Karte karte = new Maki(2);
        hand.karteHinzufuegen(karte);
        assertEquals(1, hand.getAnzahlKarten());
    }

    @Test
    public void testMehrereKartenHinzufuegen() {
        hand.karteHinzufuegen(new Maki(1));
        hand.karteHinzufuegen(new Maki(2));
        hand.karteHinzufuegen(new Maki(3));
        assertEquals(3, hand.getAnzahlKarten());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullKarteHinzufuegen() {
        hand.karteHinzufuegen(null);
    }

    @Test
    public void testKarteEntfernen() {
        Karte karte = new Maki(2);
        hand.karteHinzufuegen(karte);
        hand.karteEntfernen(karte);
        assertEquals(0, hand.getAnzahlKarten());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNichtVorhandenKarteEntfernen() {
        Karte karte = new Maki(1);
        hand.karteEntfernen(karte);  // Hand is empty
    }
}
