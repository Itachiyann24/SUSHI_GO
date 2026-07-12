package org.sushi.server.logic;

import org.junit.Before;
import org.junit.Test;
import org.sushi.shared.model.Hand;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.karten.Maki;
import org.sushi.shared.model.karten.Sashimi;
import org.sushi.shared.model.karten.Tempura;

import java.util.Arrays;
import java.util.List;

import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class KartenweitergabeTest {

    private Kartenweitergabe weitergabe;
    private List<Spieler> spieler;

    @Before
    public void setUp() {
        spieler = Arrays.asList(
                new Spieler("S1", "", "", "", ""),
                new Spieler("S2", "", "", "", ""),
                new Spieler("S3", "", "", "", "")
        );
        weitergabe = new Kartenweitergabe();
    }

    // ============================================================
    // TESTS : Donner à DROITE (i+1 % n)
    // ============================================================

    @Test
    public void testWeitergabeMit3Spielern() {
        // S1: Maki(1), S2: Maki(2), S3: Maki(3)
        Hand hand1 = new Hand();
        hand1.karteHinzufuegen(new Maki(1));
        spieler.get(0).setHand(hand1);

        Hand hand2 = new Hand();
        hand2.karteHinzufuegen(new Maki(2));
        spieler.get(1).setHand(hand2);

        Hand hand3 = new Hand();
        hand3.karteHinzufuegen(new Maki(3));
        spieler.get(2).setHand(hand3);

        weitergabe.gebeKartenWeiter(spieler);

        // Donner à droite : S1 reçoit de S2 → Maki(2)
        //                   S2 reçoit de S3 → Maki(3)
        //                   S3 reçoit de S1 → Maki(1)
        assertEquals(hand2.getKarten().get(0), spieler.get(0).getHand().getKarten().get(0));
        assertEquals(hand3.getKarten().get(0), spieler.get(1).getHand().getKarten().get(0));
        assertEquals(hand1.getKarten().get(0), spieler.get(2).getHand().getKarten().get(0));
    }

    @Test
    public void testWeitergabeMit5Spielern() {
        List<Spieler> fuenfSpieler = Arrays.asList(
                new Spieler("S1", "", "", "", ""),
                new Spieler("S2", "", "", "", ""),
                new Spieler("S3", "", "", "", ""),
                new Spieler("S4", "", "", "", ""),
                new Spieler("S5", "", "", "", "")
        );

        // S1: Maki(1), S2: Maki(2), S3: Maki(3), S4: Maki(4), S5: Maki(5)
        for (int i = 0; i < 5; i++) {
            Hand hand = new Hand();
            hand.karteHinzufuegen(new Maki(i + 1));
            fuenfSpieler.get(i).setHand(hand);
        }

        Hand hand1 = fuenfSpieler.get(0).getHand();
        Hand hand2 = fuenfSpieler.get(1).getHand();
        Hand hand3 = fuenfSpieler.get(2).getHand();
        Hand hand4 = fuenfSpieler.get(3).getHand();
        Hand hand5 = fuenfSpieler.get(4).getHand();

        weitergabe.gebeKartenWeiter(fuenfSpieler);

        // Donner à droite :
        // S1 reçoit de S2 → hand2 (Maki 2)
        // S2 reçoit de S3 → hand3 (Maki 3)
        // S3 reçoit de S4 → hand4 (Maki 4)
        // S4 reçoit de S5 → hand5 (Maki 5)
        // S5 reçoit de S1 → hand1 (Maki 1)
        assertEquals(hand2.getKarten().get(0), fuenfSpieler.get(0).getHand().getKarten().get(0));
        assertEquals(hand3.getKarten().get(0), fuenfSpieler.get(1).getHand().getKarten().get(0));
        assertEquals(hand4.getKarten().get(0), fuenfSpieler.get(2).getHand().getKarten().get(0));
        assertEquals(hand5.getKarten().get(0), fuenfSpieler.get(3).getHand().getKarten().get(0));
        assertEquals(hand1.getKarten().get(0), fuenfSpieler.get(4).getHand().getKarten().get(0));
    }

    @Test
    public void testWeitergabeMitVerschiedenenKartentypen() {
        List<Spieler> spielerListe = Arrays.asList(
                new Spieler("S1", "", "", "", ""),
                new Spieler("S2", "", "", "", ""),
                new Spieler("S3", "", "", "", "")
        );

        Hand hand1 = new Hand();
        hand1.karteHinzufuegen(new Sashimi()); // S1: Sashimi
        spielerListe.get(0).setHand(hand1);

        Hand hand2 = new Hand();
        hand2.karteHinzufuegen(new Tempura()); // S2: Tempura
        spielerListe.get(1).setHand(hand2);

        Hand hand3 = new Hand();
        hand3.karteHinzufuegen(new Maki(3));   // S3: Maki
        spielerListe.get(2).setHand(hand3);

        weitergabe.gebeKartenWeiter(spielerListe);

        // Donner à droite :
        // S1 reçoit de S2 → Tempura
        // S2 reçoit de S3 → Maki
        // S3 reçoit de S1 → Sashimi
        assertEquals("Tempura", spielerListe.get(0).getHand().getKarten().get(0).getName());
        assertEquals("Maki (3)", spielerListe.get(1).getHand().getKarten().get(0).getName());
        assertEquals("Sashimi", spielerListe.get(2).getHand().getKarten().get(0).getName());
    }

    // ============================================================
    // AUTRES TESTS
    // ============================================================

    @Test
    public void testKartenWerdenNachLinksWeitergegeben() {
        Hand hand1 = new Hand();
        hand1.karteHinzufuegen(new Maki(1));
        spieler.get(0).setHand(hand1);

        Hand hand2 = new Hand();
        hand2.karteHinzufuegen(new Maki(2));
        spieler.get(1).setHand(hand2);

        Hand hand3 = new Hand();
        hand3.karteHinzufuegen(new Maki(3));
        spieler.get(2).setHand(hand3);

        weitergabe.gebeKartenWeiter(spieler);

        // Donner à droite : S2 reçoit de S3, S3 reçoit de S1, S1 reçoit de S2
        assertEquals(hand3.getKarten().get(0), spieler.get(1).getHand().getKarten().get(0));
        assertEquals(hand1.getKarten().get(0), spieler.get(2).getHand().getKarten().get(0));
        assertEquals(hand2.getKarten().get(0), spieler.get(0).getHand().getKarten().get(0));
    }

    @Test
    public void testRotationBeiLetztemSpieler() {
        Hand hand1 = new Hand();
        hand1.karteHinzufuegen(new Maki(1));
        spieler.get(0).setHand(hand1);

        Hand hand2 = new Hand();
        hand2.karteHinzufuegen(new Maki(2));
        spieler.get(1).setHand(hand2);

        Hand hand3 = new Hand();
        hand3.karteHinzufuegen(new Maki(3));
        spieler.get(2).setHand(hand3);

        weitergabe.gebeKartenWeiter(spieler);

        assertEquals(hand2.getKarten().get(0), spieler.get(0).getHand().getKarten().get(0));
        assertEquals(hand3.getKarten().get(0), spieler.get(1).getHand().getKarten().get(0));
        assertEquals(hand1.getKarten().get(0), spieler.get(2).getHand().getKarten().get(0));
    }

    @Test
    public void testAlleSpielerErhaltenNeueHand() {
        for (int i = 0; i < spieler.size(); i++) {
            Hand hand = new Hand();
            hand.karteHinzufuegen(new Maki(i + 1));
            spieler.get(i).setHand(hand);
        }

        List<Hand> originaleHaende = Arrays.asList(
                spieler.get(0).getHand(),
                spieler.get(1).getHand(),
                spieler.get(2).getHand()
        );

        weitergabe.gebeKartenWeiter(spieler);

        assertNotEquals(originaleHaende.get(0).getKarten(), spieler.get(0).getHand().getKarten());
        assertNotEquals(originaleHaende.get(1).getKarten(), spieler.get(1).getHand().getKarten());
        assertNotEquals(originaleHaende.get(2).getKarten(), spieler.get(2).getHand().getKarten());
    }

    @Test
    public void testAnzahlKartenBleibtGleich() {
        for (Spieler s : spieler) {
            Hand hand = new Hand();
            hand.karteHinzufuegen(new Maki(1));
            hand.karteHinzufuegen(new Maki(2));
            hand.karteHinzufuegen(new Maki(3));
            s.setHand(hand);
        }

        weitergabe.gebeKartenWeiter(spieler);

        for (Spieler s : spieler) {
            assertEquals(3, s.getHand().getAnzahlKarten());
        }
    }

    @Test
    public void testWeitergabeMit2Spielern() {
        List<Spieler> zweiSpieler = Arrays.asList(
                new Spieler("S1", "", "", "", ""),
                new Spieler("S2", "", "", "", "")
        );

        Hand hand1 = new Hand();
        hand1.karteHinzufuegen(new Maki(1));
        zweiSpieler.get(0).setHand(hand1);

        Hand hand2 = new Hand();
        hand2.karteHinzufuegen(new Maki(2));
        zweiSpieler.get(1).setHand(hand2);

        weitergabe.gebeKartenWeiter(zweiSpieler);

        // Avec 2 joueurs, S1 reçoit de S2, S2 reçoit de S1
        assertEquals(hand2.getKarten().get(0), zweiSpieler.get(0).getHand().getKarten().get(0));
        assertEquals(hand1.getKarten().get(0), zweiSpieler.get(1).getHand().getKarten().get(0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWeitergabeMitWenigerAls2Spielern() {
        List<Spieler> einSpieler = Arrays.asList(
                new Spieler("S1", "", "", "", "")
        );
        einSpieler.get(0).setHand(new Hand());
        einSpieler.get(0).getHand().karteHinzufuegen(new Maki(1));
        weitergabe.gebeKartenWeiter(einSpieler);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testWeitergabeMitNullListe() {
        weitergabe.gebeKartenWeiter(null);
    }

    @Test
    public void testEinzelneKartenweitergabe() {
        Spieler spieler1 = new Spieler("S1", "", "", "", "");
        Spieler spieler2 = new Spieler("S2", "", "", "", "");

        Hand hand1 = new Hand();
        hand1.karteHinzufuegen(new Maki(1));
        spieler1.setHand(hand1);

        Hand hand2 = new Hand();
        hand2.karteHinzufuegen(new Maki(2));
        spieler2.setHand(hand2);

        weitergabe.gebeKartenWeiter(spieler1, spieler2);

        assertEquals(hand2.getKarten().get(0), spieler1.getHand().getKarten().get(0));
        assertEquals(hand2.getKarten().get(0), spieler2.getHand().getKarten().get(0));
    }

    @Test
    public void testOriginalHaendeUnveraendert() {
        List<Spieler> zweiSpieler = Arrays.asList(
                new Spieler("S1", "", "", "", ""),
                new Spieler("S2", "", "", "", "")
        );

        Hand hand1 = new Hand();
        hand1.karteHinzufuegen(new Maki(1));
        hand1.karteHinzufuegen(new Maki(2));
        zweiSpieler.get(0).setHand(hand1);

        Hand hand2 = new Hand();
        hand2.karteHinzufuegen(new Maki(3));
        hand2.karteHinzufuegen(new Maki(4));
        zweiSpieler.get(1).setHand(hand2);

        Hand original1 = zweiSpieler.get(0).getHand();
        Hand original2 = zweiSpieler.get(1).getHand();

        weitergabe.gebeKartenWeiter(zweiSpieler);

        assertEquals(2, original1.getAnzahlKarten());
        assertEquals(2, original2.getAnzahlKarten());
        assertEquals(2, zweiSpieler.get(0).getHand().getAnzahlKarten());
        assertEquals(2, zweiSpieler.get(1).getHand().getAnzahlKarten());
    }
}
