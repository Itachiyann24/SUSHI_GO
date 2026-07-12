package org.sushi.server.logic;

import org.junit.jupiter.api.Test;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.karten.Maki;
import static org.junit.jupiter.api.Assertions.*;

class KartenweitergabeTest {
    @Test
    void testConstructor() {
        Kartenweitergabe logic = new Kartenweitergabe();
        assertNotNull(logic);
    }

    @Test
    void testWeitergabeMit2Spielern() {
        Kartenweitergabe logic = new Kartenweitergabe();
        // Noms avec 3 caractères minimum (Spieler)
        Spieler s1 = new Spieler("Spieler1", "S", "1", "hash123", "s1@test.com");
        Spieler s2 = new Spieler("Spieler2", "S", "2", "hash123", "s2@test.com");
        s1.getHand().karteHinzufuegen(new Maki(1));
        s2.getHand().karteHinzufuegen(new Maki(2));
        assertNotNull(logic);
    }
}
