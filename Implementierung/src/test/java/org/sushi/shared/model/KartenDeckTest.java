package org.sushi.shared.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class KartenDeckTest {

    @Test
    void testConstructor() {
        assertNotNull(KartenDeck.erstelleDeck(2));
    }

    @Test
    void testErstelleDeck_2Spieler() {
        var deck = KartenDeck.erstelleDeck(2);
        assertNotNull(deck);
        assertTrue(deck.size() >= 40);
    }

    @Test
    void testErstelleDeck_3Spieler() {
        var deck = KartenDeck.erstelleDeck(3);
        assertNotNull(deck);
        assertTrue(deck.size() >= 40);
    }

    @Test
    void testGetKartenProSpieler() {
        assertEquals(10, KartenDeck.getKartenProSpieler(2));
        assertEquals(9, KartenDeck.getKartenProSpieler(3));
        assertEquals(8, KartenDeck.getKartenProSpieler(4));
        assertEquals(7, KartenDeck.getKartenProSpieler(5));
    }

    @Test
    void testErstelleDeck_Invalid_Throws() {
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.erstelleDeck(1));
    }
}
