package org.sushi.server.logic;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.*;
import org.sushi.shared.model.karten.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class KartenweitergabeTest {

    private Kartenweitergabe kartenweitergabe;
    private Spieler s1;
    private Spieler s2;
    private Spieler s3;
    private List<Spieler> spieler;

    @BeforeEach
    void setUp() {
        kartenweitergabe = new Kartenweitergabe();
        s1 = new Spieler("Spieler1", "S", "1", "hash123456", "s1@test.com");
        s2 = new Spieler("Spieler2", "S", "2", "hash123456", "s2@test.com");
        s3 = new Spieler("Spieler3", "S", "3", "hash123456", "s3@test.com");
        spieler = Arrays.asList(s1, s2, s3);
    }

    @Test
    void testConstructor() {
        assertNotNull(kartenweitergabe);
    }

    @Test
    void testWeitergabeMit2Spielern() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s1.getHand().karteHinzufuegen(new Maki(2));
        s2.getHand().karteHinzufuegen(new Maki(3));
        s2.getHand().karteHinzufuegen(new Tempura());
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(Arrays.asList(s1, s2));
        });
        assertEquals(2, s1.getHand().getAnzahlKarten());
        assertEquals(2, s2.getHand().getAnzahlKarten());
    }

    @Test
    void testWeitergabeMit3Spielern() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s2.getHand().karteHinzufuegen(new Maki(2));
        s3.getHand().karteHinzufuegen(new Maki(3));
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(spieler);
        });
        assertEquals(1, s1.getHand().getAnzahlKarten());
        assertEquals(1, s2.getHand().getAnzahlKarten());
        assertEquals(1, s3.getHand().getAnzahlKarten());
    }

    @Test
    void testWeitergabeMit5Spielern() {
        List<Spieler> spieler5 = new ArrayList<>();
        int[] rollen = {1, 2, 3, 1, 2};
        for (int i = 0; i < 5; i++) {
            Spieler s = new Spieler("Spieler" + (i+1), "S", "" + (i+1), "hash123456", "s" + (i+1) + "@test.com");
            s.getHand().karteHinzufuegen(new Maki(rollen[i]));
            spieler5.add(s);
        }
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(spieler5);
        });
        for (Spieler s : spieler5) {
            assertEquals(1, s.getHand().getAnzahlKarten());
        }
    }

    @Test
    void testWeitergabeMitVerschiedenenKarten() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s2.getHand().karteHinzufuegen(new Tempura());
        s3.getHand().karteHinzufuegen(new Sashimi());
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(spieler);
        });
        assertEquals(1, s1.getHand().getAnzahlKarten());
        assertEquals(1, s2.getHand().getAnzahlKarten());
        assertEquals(1, s3.getHand().getAnzahlKarten());
    }

    @Test
    void testWeitergabeEinzelneKarten() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s2.getHand().karteHinzufuegen(new Maki(2));
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(s1, s2);
        });
        // Après passage, les cartes sont échangées
        // s1 reçoit les cartes de s2 (1 carte) et s2 reçoit les cartes de s1 (1 carte)
        assertEquals(1, s1.getHand().getAnzahlKarten());
        assertEquals(1, s2.getHand().getAnzahlKarten());
    }

    @Test
    void testWeitergabeNullListe_Throws() {
        assertThrows(IllegalArgumentException.class, () -> {
            kartenweitergabe.gebeKartenWeiter((List<Spieler>) null);
        });
    }

    @Test
    void testWeitergabeWithSinglePlayer_Throws() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        assertThrows(IllegalArgumentException.class, () -> {
            kartenweitergabe.gebeKartenWeiter(Arrays.asList(s1));
        });
    }

    @Test
    void testWeitergabeEinzelneKarten_Null_Throws() {
        assertThrows(IllegalArgumentException.class, () -> {
            kartenweitergabe.gebeKartenWeiter(null, s2);
        });
    }

    @Test
    void testWeitergabeWith2SpielernAndMultipleCards() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s1.getHand().karteHinzufuegen(new Maki(2));
        s2.getHand().karteHinzufuegen(new Maki(3));
        s2.getHand().karteHinzufuegen(new Tempura());
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(Arrays.asList(s1, s2));
        });
        assertEquals(2, s1.getHand().getAnzahlKarten());
        assertEquals(2, s2.getHand().getAnzahlKarten());
    }
}
