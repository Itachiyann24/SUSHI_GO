package org.sushi.shared.model;

import org.junit.jupiter.api.Test;
import org.sushi.shared.model.karten.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class KartenDeckTest {
    @Test
    void testGetKartenProSpieler() {
        assertEquals(10, KartenDeck.getKartenProSpieler(2));
        assertEquals(9, KartenDeck.getKartenProSpieler(3));
        assertEquals(8, KartenDeck.getKartenProSpieler(4));
        assertEquals(7, KartenDeck.getKartenProSpieler(5));
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.getKartenProSpieler(1));
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.getKartenProSpieler(6));
    }

    @Test
    void testGetGesamtKartenAnzahl() {
        assertEquals(20, KartenDeck.getGesamtKartenAnzahl(2));
        assertEquals(27, KartenDeck.getGesamtKartenAnzahl(3));
        assertEquals(32, KartenDeck.getGesamtKartenAnzahl(4));
        assertEquals(35, KartenDeck.getGesamtKartenAnzahl(5));
    }

    @Test
    void testErstelleDeck() {
        var deck = KartenDeck.erstelleDeck(2);
        assertNotNull(deck);
        assertFalse(deck.isEmpty());
        assertTrue(deck.size() >= 50);
    }

    @Test
    void testErstelleDeckWithDifferentPlayers() {
        var deck2 = KartenDeck.erstelleDeck(2);
        var deck3 = KartenDeck.erstelleDeck(3);
        assertNotEquals(deck2.size(), deck3.size());
    }

    @Test
    void testVerteileKarten() {
        var deck = KartenDeck.erstelleDeck(2);
        var haende = KartenDeck.verteileKarten(deck, 2);
        assertNotNull(haende);
        assertEquals(2, haende.size());
        assertEquals(10, haende.get(0).size());
        assertEquals(10, haende.get(1).size());
    }

    @Test
    void testVerteileKartenWith3Players() {
        var deck = KartenDeck.erstelleDeck(3);
        var haende = KartenDeck.verteileKarten(deck, 3);
        assertNotNull(haende);
        assertEquals(3, haende.size());
        assertEquals(9, haende.get(0).size());
        assertEquals(9, haende.get(1).size());
        assertEquals(9, haende.get(2).size());
    }

    @Test
    void testVerteileKartenWithNullDeck() {
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.verteileKarten(null, 2));
    }

    @Test
    void testErstelleDeckThrowsForInvalidCount() {
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.erstelleDeck(0));
        assertThrows(IllegalArgumentException.class, () -> KartenDeck.erstelleDeck(6));
    }

    @Test
    void testVerteileKartenWithInsufficientCards() {
        var deck = KartenDeck.erstelleDeck(2);
        // Enlève des cartes pour tester le remplissage
        while (deck.size() > 5) {
            deck.remove(0);
        }
        // Le deck sera complété avec des DummyKarten
        var haende = KartenDeck.verteileKarten(deck, 2);
        assertNotNull(haende);
    }
}
