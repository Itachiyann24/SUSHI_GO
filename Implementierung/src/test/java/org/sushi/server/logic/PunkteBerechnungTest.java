package org.sushi.server.logic;

import org.junit.jupiter.api.*;
import org.sushi.shared.model.*;
import org.sushi.shared.model.karten.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class PunkteBerechnungTest {

    private PunkteBerechnung punkteBerechnung;
    private Runde runde;
    private Spieler spieler1;
    private Spieler spieler2;
    private List<Spieler> spieler;

    @BeforeEach
    void setUp() {
        punkteBerechnung = new PunkteBerechnung();
        spieler1 = new Spieler("Spieler1", "S", "1", "hash123456", "s1@test.com");
        spieler2 = new Spieler("Spieler2", "S", "2", "hash123456", "s2@test.com");
        spieler = Arrays.asList(spieler1, spieler2);
        runde = new Runde(1, spieler);
    }

    @Test
    @DisplayName("2 Tempura = 5 points")
    void testTempura_2Karten_5Punkte() {
        runde.karteAusspielen(spieler1, new Tempura());
        runde.karteAusspielen(spieler1, new Tempura());
        punkteBerechnung.werteRundeAus(runde);
        assertEquals(5, spieler1.getPunkte());
    }

    @Test
    @DisplayName("4 Tempura = 10 points")
    void testTempura_4Karten_10Punkte() {
        for (int i = 0; i < 4; i++) {
            runde.karteAusspielen(spieler1, new Tempura());
        }
        punkteBerechnung.werteRundeAus(runde);
        assertEquals(10, spieler1.getPunkte());
    }

    @Test
    @DisplayName("3 Sashimi = 10 points")
    void testSashimi_3Karten_10Punkte() {
        for (int i = 0; i < 3; i++) {
            runde.karteAusspielen(spieler1, new Sashimi());
        }
        punkteBerechnung.werteRundeAus(runde);
        assertEquals(10, spieler1.getPunkte());
    }

    @Test
    @DisplayName("Nigiri Thunfisch = 3 points")
    void testNigiri_Thunfisch_3Points() {
        runde.karteAusspielen(spieler1, new Nigiri(NigiriTyp.THUNFISCH));
        punkteBerechnung.werteRundeAus(runde);
        assertEquals(3, spieler1.getPunkte());
    }

    @Test
    @DisplayName("Nigiri Lachs = 2 points")
    void testNigiri_Lachs_2Points() {
        runde.karteAusspielen(spieler1, new Nigiri(NigiriTyp.LACHS));
        punkteBerechnung.werteRundeAus(runde);
        assertEquals(2, spieler1.getPunkte());
    }

    @Test
    @DisplayName("Nigiri Ei = 1 point")
    void testNigiri_Ei_1Point() {
        runde.karteAusspielen(spieler1, new Nigiri(NigiriTyp.EI));
        punkteBerechnung.werteRundeAus(runde);
        assertEquals(1, spieler1.getPunkte());
    }

    @Test
    @DisplayName("Wasabi + Nigiri Thunfisch = 9 points")
    void testWasabiNigiri_Thunfisch_9Points() {
        runde.karteAusspielen(spieler1, new Wasabi());
        runde.karteAusspielen(spieler1, new Nigiri(NigiriTyp.THUNFISCH));
        punkteBerechnung.werteRundeAus(runde);
        assertEquals(9, spieler1.getPunkte());
    }

    @Test
    @DisplayName("1 Teigtasche = 1")
    void testTeigtasche_1Karte_1() {
        runde.karteAusspielen(spieler1, new Teigtasche());
        punkteBerechnung.werteRundeAus(runde);
        assertEquals(1, spieler1.getPunkte());
    }

    @Test
    @DisplayName("5 Teigtasche = 15")
    void testTeigtasche_5Karten_15() {
        for (int i = 0; i < 5; i++) {
            runde.karteAusspielen(spieler1, new Teigtasche());
        }
        punkteBerechnung.werteRundeAus(runde);
        assertEquals(15, spieler1.getPunkte());
    }

    @Test
    @DisplayName("Maki - seulement un joueur = 6 points")
    void testMaki_UnSeulJoueur_6() {
        runde.karteAusspielen(spieler1, new Maki(3));
        runde.karteAusspielen(spieler1, new Maki(3));
        runde.karteAusspielen(spieler2, new Tempura());
        punkteBerechnung.werteRundeAus(runde);
        // spieler1 a 6 rouleaux, spieler2 n'a pas de Maki
        // spieler1 = 6 points, spieler2 = 0 points
        assertEquals(6, spieler1.getPunkte());
        assertEquals(0, spieler2.getPunkte());
    }

    @Test
    @DisplayName("Maki - deux joueurs avec des rouleaux")
    void testMaki_DeuxJoueurs() {
        runde.karteAusspielen(spieler1, new Maki(3));
        runde.karteAusspielen(spieler2, new Maki(1));
        punkteBerechnung.werteRundeAus(runde);
        // spieler1 a 3 rouleaux, spieler2 a 1 rouleau
        // spieler1 = 6 points, spieler2 = 3 points (deuxième place)
        assertEquals(6, spieler1.getPunkte());
        assertEquals(3, spieler2.getPunkte());
    }

    @Test
    @DisplayName("Maki - deuxième place = 3")
    void testMaki_DeuxiemePlace_3() {
        runde.karteAusspielen(spieler1, new Maki(3));
        runde.karteAusspielen(spieler2, new Maki(3));
        runde.karteAusspielen(spieler2, new Maki(1));
        punkteBerechnung.werteRundeAus(runde);
        // spieler1 a 3 rouleaux, spieler2 a 4 rouleaux (3+1)
        // spieler2 = 6 points (première place), spieler1 = 3 points (deuxième place)
        assertEquals(3, spieler1.getPunkte());
        assertEquals(6, spieler2.getPunkte());
    }

    @Test
    @DisplayName("Mélange de cartes - addition des points")
    void testMelangeCartes_Addition() {
        runde.karteAusspielen(spieler1, new Tempura());
        runde.karteAusspielen(spieler1, new Tempura()); // 5 points
        runde.karteAusspielen(spieler1, new Sashimi());
        runde.karteAusspielen(spieler1, new Sashimi());
        runde.karteAusspielen(spieler1, new Sashimi()); // 10 points
        runde.karteAusspielen(spieler1, new Nigiri(NigiriTyp.LACHS)); // 2 points
        punkteBerechnung.werteRundeAus(runde);
        assertEquals(17, spieler1.getPunkte());
    }

    @Test
    @DisplayName("Pudding - plus de puddings = +6")
    void testPudding_PlusPuddings_Plus6() {
        List<Runde> runden = new ArrayList<>();
        Runde r1 = new Runde(1, spieler);
        Runde r2 = new Runde(2, spieler);
        Runde r3 = new Runde(3, spieler);
        r1.karteAusspielen(spieler1, new Pudding());
        r1.karteAusspielen(spieler2, new Pudding());
        r2.karteAusspielen(spieler1, new Pudding());
        r2.karteAusspielen(spieler2, new Pudding());
        r3.karteAusspielen(spieler1, new Pudding());
        r3.karteAusspielen(spieler2, new Pudding());
        runden = Arrays.asList(r1, r2, r3);
        punkteBerechnung.berechnePuddingBonus(spieler, runden);
        // spieler1 a 3 puddings, spieler2 a 3 puddings -> égalité
        // Les deux reçoivent 6 points
        assertEquals(6, spieler1.getPunkte());
        assertEquals(6, spieler2.getPunkte());
    }

    @Test
    @DisplayName("Pudding - pas de puddings = pas de bonus")
    void testPudding_PasDePuddings_PasDeBonus() {
        List<Runde> runden = new ArrayList<>();
        Runde r1 = new Runde(1, spieler);
        Runde r2 = new Runde(2, spieler);
        Runde r3 = new Runde(3, spieler);
        runden = Arrays.asList(r1, r2, r3);
        punkteBerechnung.berechnePuddingBonus(spieler, runden);
        assertEquals(0, spieler1.getPunkte());
        assertEquals(0, spieler2.getPunkte());
    }
}
