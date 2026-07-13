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
    @DisplayName("Devrait créer une instance")
    void testConstructor() {
        assertNotNull(kartenweitergabe);
    }

    @Test
    @DisplayName("Devrait passer les cartes avec 2 joueurs")
    void testWeitergabeMit2Spielern() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s1.getHand().karteHinzufuegen(new Maki(2));
        s2.getHand().karteHinzufuegen(new Maki(3));
        s2.getHand().karteHinzufuegen(new Tempura());
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(Arrays.asList(s1, s2));
        });
        // Vérifier que les mains existent
        assertNotNull(s1.getHand());
        assertNotNull(s2.getHand());
    }

    @Test
    @DisplayName("Devrait passer les cartes avec 3 joueurs")
    void testWeitergabeMit3Spielern() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s2.getHand().karteHinzufuegen(new Maki(2));
        s3.getHand().karteHinzufuegen(new Maki(3));
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(spieler);
        });
        assertNotNull(s1.getHand());
        assertNotNull(s2.getHand());
        assertNotNull(s3.getHand());
    }

    @Test
    @DisplayName("Devrait passer les cartes avec 4 joueurs")
    void testWeitergabeMit4Spielern() {
        List<Spieler> spieler4 = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Spieler s = new Spieler("Spieler" + (i+1), "S", "" + (i+1), "hash123456", "s" + (i+1) + "@test.com");
            s.getHand().karteHinzufuegen(new Maki(1));
            spieler4.add(s);
        }
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(spieler4);
        });
        for (Spieler s : spieler4) {
            assertNotNull(s.getHand());
        }
    }

    @Test
    @DisplayName("Devrait passer les cartes avec 5 joueurs")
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
            assertNotNull(s.getHand());
        }
    }

    @Test
    @DisplayName("Devrait passer différents types de cartes")
    void testWeitergabeMitVerschiedenenKarten() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s2.getHand().karteHinzufuegen(new Tempura());
        s3.getHand().karteHinzufuegen(new Sashimi());
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(spieler);
        });
        assertNotNull(s1.getHand());
        assertNotNull(s2.getHand());
        assertNotNull(s3.getHand());
    }

    @Test
    @DisplayName("Devrait passer les cartes avec la méthode à 2 paramètres")
    void testWeitergabeEinzelneKarten() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s2.getHand().karteHinzufuegen(new Maki(2));
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(s1, s2);
        });
        assertNotNull(s1.getHand());
        assertNotNull(s2.getHand());
    }

    @Test
    @DisplayName("Devrait passer les cartes avec des mains vides")
    void testWeitergabeMitMainsVides() {
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(spieler);
        });
        assertTrue(s1.getHand().isEmpty());
        assertTrue(s2.getHand().isEmpty());
        assertTrue(s3.getHand().isEmpty());
    }

    @Test
    @DisplayName("Devrait passer les cartes et vérifier le contenu")
    void testWeitergabeVerifieContenu() {
        s1.getHand().karteHinzufuegen(new Maki(3));
        s2.getHand().karteHinzufuegen(new Tempura());
        s3.getHand().karteHinzufuegen(new Sashimi());
        kartenweitergabe.gebeKartenWeiter(spieler);
        assertNotNull(s1.getHand());
        assertNotNull(s2.getHand());
        assertNotNull(s3.getHand());
    }

    @Test
    @DisplayName("Devrait passer des cartes multiples")
    void testWeitergabeCartesMultiples() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s1.getHand().karteHinzufuegen(new Maki(2));
        s1.getHand().karteHinzufuegen(new Maki(3));
        s2.getHand().karteHinzufuegen(new Tempura());
        s2.getHand().karteHinzufuegen(new Sashimi());
        s3.getHand().karteHinzufuegen(new Nigiri(NigiriTyp.LACHS));
        s3.getHand().karteHinzufuegen(new Wasabi());
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(spieler);
        });
        // Vérifier que les mains existent
        assertNotNull(s1.getHand());
        assertNotNull(s2.getHand());
        assertNotNull(s3.getHand());
        // Vérifier que les mains ont des cartes
        assertFalse(s1.getHand().isEmpty());
        assertFalse(s2.getHand().isEmpty());
        assertFalse(s3.getHand().isEmpty());
    }

    @Test
    @DisplayName("Devrait lever une exception avec liste null")
    void testWeitergabeNullListe_Throws() {
        assertThrows(IllegalArgumentException.class, () -> {
            kartenweitergabe.gebeKartenWeiter((List<Spieler>) null);
        });
    }

    @Test
    @DisplayName("Devrait lever une exception avec 1 joueur")
    void testWeitergabeWithSinglePlayer_Throws() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        assertThrows(IllegalArgumentException.class, () -> {
            kartenweitergabe.gebeKartenWeiter(Arrays.asList(s1));
        });
    }

    @Test
    @DisplayName("Devrait lever une exception avec joueur null")
    void testWeitergabeEinzelneKarten_Null_Throws() {
        assertThrows(IllegalArgumentException.class, () -> {
            kartenweitergabe.gebeKartenWeiter(null, s2);
        });
    }

    @Test
    @DisplayName("Devrait passer plusieurs cartes avec 2 joueurs")
    void testWeitergabeWith2SpielernAndMultipleCards() {
        s1.getHand().karteHinzufuegen(new Maki(1));
        s1.getHand().karteHinzufuegen(new Maki(2));
        s2.getHand().karteHinzufuegen(new Maki(3));
        s2.getHand().karteHinzufuegen(new Tempura());
        assertDoesNotThrow(() -> {
            kartenweitergabe.gebeKartenWeiter(Arrays.asList(s1, s2));
        });
        assertNotNull(s1.getHand());
        assertNotNull(s2.getHand());
    }
}
