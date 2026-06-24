cat > src/test/java/org/sushi/server/logic/KartenweitergabeTest.java << 'EOF'
        package org.sushi.server.logic;

import org.junit.Before;
import org.junit.Test;
import org.sushi.shared.model.Hand;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.karten.Maki;
import org.sushi.shared.model.karten.Sashimi;
import org.sushi.shared.model.karten.Tempura;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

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

        // Vérification: S2 reçoit de S1, S3 reçoit de S2, S1 reçoit de S3 (Rotation)
        assertEquals(hand1.getKarten().get(0), spieler.get(1).getHand().getKarten().get(0));
        assertEquals(hand2.getKarten().get(0), spieler.get(2).getHand().getKarten().get(0));
        assertEquals(hand3.getKarten().get(0), spieler.get(0).getHand().getKarten().get(0));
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

        // S1 reçoit de S3, S2 reçoit de S1, S3 reçoit de S2
        assertEquals(hand3.getKarten().get(0), spieler.get(0).getHand().getKarten().get(0));
        assertEquals(hand1.getKarten().get(0), spieler.get(1).getHand().getKarten().get(0));
        assertEquals(hand2.getKarten().get(0), spieler.get(2).getHand().getKarten().get(0));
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

        // Avec 2 joueurs, S1 reçoit de S2 et S2 reçoit de S1
        assertEquals(hand2.getKarten().get(0), zweiSpieler.get(0).getHand().getKarten().get(0));
        assertEquals(hand1.getKarten().get(0), zweiSpieler.get(1).getHand().getKarten().get(0));
    }

    @Test
    public void testWeitergabeMit3Spielern() {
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

        // S1 reçoit de S3, S2 reçoit de S1, S3 reçoit de S2
        assertEquals(hand3.getKarten().get(0), spieler.get(0).getHand().getKarten().get(0));
        assertEquals(hand1.getKarten().get(0), spieler.get(1).getHand().getKarten().get(0));
        assertEquals(hand2.getKarten().get(0), spieler.get(2).getHand().getKarten().get(0));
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

        for (int i = 0; i < 5; i++) {
            Hand hand = new Hand();
            hand.karteHinzufuegen(new Maki(i + 1));
            fuenfSpieler.get(i).setHand(hand);
        }

        weitergabe.gebeKartenWeiter(fuenfSpieler);

        // S1 reçoit de S5, S2 reçoit de S1, S3 reçoit de S2, S4 reçoit de S3, S5 reçoit de S4
        assertEquals(new Maki(5).getClass(), fuenfSpieler.get(0).getHand().getKarten().get(0).getClass());
        assertEquals(new Maki(1).getClass(), fuenfSpieler.get(1).getHand().getKarten().get(0).getClass());
        assertEquals(new Maki(2).getClass(), fuenfSpieler.get(2).getHand().getKarten().get(0).getClass());
        assertEquals(new Maki(3).getClass(), fuenfSpieler.get(3).getHand().getKarten().get(0).getClass());
        assertEquals(new Maki(4).getClass(), fuenfSpieler.get(4).getHand().getKarten().get(0).getClass());

        for (Spieler s : fuenfSpieler) {
            assertEquals(1, s.getHand().getAnzahlKarten());
        }
    }

    @Test
    public void testWeitergabeMitVerschiedenenKartentypen() {
        List<Spieler> spielerListe = Arrays.asList(
                new Spieler("S1", "", "", "", ""),
                new Spieler("S2", "", "", "", ""),
                new Spieler("S3", "", "", "", "")
        );

        Hand hand1 = new Hand();
        hand1.karteHinzufuegen(new Sashimi());
        spielerListe.get(0).setHand(hand1);

        Hand hand2 = new Hand();
        hand2.karteHinzufuegen(new Tempura());
        spielerListe.get(1).setHand(hand2);

        Hand hand3 = new Hand();
        hand3.karteHinzufuegen(new Maki(3));
        spielerListe.get(2).setHand(hand3);

        weitergabe.gebeKartenWeiter(spielerListe);

        // S1 reçoit de S3 (Maki), S2 reçoit de S1 (Sashimi), S3 reçoit de S2 (Tempura)
        assertEquals("Maki (3)", spielerListe.get(0).getHand().getKarten().get(0).getName());
        assertEquals("Sashimi", spielerListe.get(1).getHand().getKarten().get(0).getName());
        assertEquals("Tempura", spielerListe.get(2).getHand().getKarten().get(0).getName());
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

        // Les originales doivent avoir 2 cartes chacune
        assertEquals(2, original1.getAnzahlKarten());
        assertEquals(2, original2.getAnzahlKarten());

        // Les Spieler après échange ont aussi 2 cartes
        assertEquals(2, zweiSpieler.get(0).getHand().getAnzahlKarten());
        assertEquals(2, zweiSpieler.get(1).getHand().getAnzahlKarten());
    }
}
EOF
