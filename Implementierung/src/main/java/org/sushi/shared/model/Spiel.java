package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.karten.*;

import java.util.*;
import java.util.stream.Collectors;

public class Spiel {

    public static final int MAX_RUNDEN = 3;

    private int rundeNr;
    private List<Spieler> spielerListe;
    private Map<Spieler, List<Karte>> kartenHaende;
    private int punkteStand;
    private final String spielId;
    private final List<Runde> runden;
    private boolean istBeendet;
    private Spieler gewinner;
    private KartenDeck deck;

    public Spiel(List<Spieler> spieler) {
        this.spielId = UUID.randomUUID().toString();
        this.spielerListe = new ArrayList<>(spieler);
        this.runden = new ArrayList<>();
        this.rundeNr = 0;
        this.istBeendet = false;
        this.punkteStand = 0;
        this.deck = null;
        this.kartenHaende = new HashMap<>();

        for (Spieler s : this.spielerListe) {
            s.setPunkte(0);
        }

        System.out.println("Neues Spiel erstellt mit " + spieler.size() + " Spielern");
    }

    public void starteSpiel() {
        System.out.println("\n=== SPIEL STARTET MIT " + spielerListe.size() + " SPIELERN ===");

        for (int i = 1; i <= MAX_RUNDEN; i++) {
            runden.add(new Runde(i, spielerListe));
            System.out.println("Runde " + i + " wurde erstellt");
        }

        starteRunde(1);
    }

    public void starteRunde(int rundenNummer) {
        this.rundeNr = rundenNummer;
        System.out.println("\n========== RUNDE " + rundenNummer + " ==========");

        verteileKarten(rundenNummer);
        spieleRunde(rundenNummer);

        Runde runde = runden.get(rundenNummer - 1);
        runde.werteRundeAus();

        zeigePunktestand();
    }

    private void verteileKarten(int rundenNummer) {
        int kartenProSpieler = getKartenAnzahlProSpieler();
        int totalBenötigt = kartenProSpieler * spielerListe.size();

        System.out.println("\n--- Kartenverteilung für Runde " + rundenNummer + " ---");
        System.out.println("Karten pro Spieler: " + kartenProSpieler);
        System.out.println("Anzahl Spieler: " + spielerListe.size());
        System.out.println("Benötigte Karten insgesamt: " + totalBenötigt);

        deck = new KartenDeck();
        deck.mischen();
        System.out.println("Deck erstellt und gemischt mit " + deck.getAnzahlKarten() + " Karten");

        for (Spieler s : spielerListe) {
            List<Karte> handKarten = deck.zieheKarten(kartenProSpieler);
            Hand hand = new Hand(handKarten);
            s.setHand(hand);

            System.out.println("  " + s.getBenutzername() + " hat " + handKarten.size() + " Karten erhalten");
            System.out.print("    Karten: ");
            for (Karte k : handKarten) {
                System.out.print(k.getName() + ", ");
            }
            System.out.println();
        }

        System.out.println("Verbleibende Karten im Deck: " + deck.getAnzahlKarten());
        System.out.println("--- Ende Kartenverteilung ---\n");
    }

    public int getKartenAnzahlProSpieler() {
        switch (spielerListe.size()) {
            case 2: return 10;
            case 3: return 9;
            case 4: return 8;
            case 5: return 7;
            default: return 8;
        }
    }

    private void spieleRunde(int rundenNummer) {
        Runde runde = runden.get(rundenNummer - 1);
        int kartenProSpieler = getKartenAnzahlProSpieler();

        System.out.println("\n--- Starte Runde " + rundenNummer + " mit " + kartenProSpieler + " Zügen ---");

        for (int zug = 1; zug <= kartenProSpieler; zug++) {
            System.out.println("\n--- Zug " + zug + " von " + kartenProSpieler + " ---");

            for (Spieler s : spielerListe) {
                if (!s.getHand().isEmpty()) {
                    // TODO: Echte Kartenauswahl durch Spieler/Bot
                    Karte gewaehlteKarte = s.getHand().getKarten().get(0);
                    s.getHand().karteEntfernen(0);
                    runde.karteAusspielen(s, gewaehlteKarte);
                    System.out.println("  " + s.getBenutzername() + " spielt: " + gewaehlteKarte.getName());
                } else {
                    System.out.println("  " + s.getBenutzername() + " hat keine Karten mehr!");
                }
            }

            if (zug < kartenProSpieler) {
                gebeKartenWeiter();
            } else {
                System.out.println("  Letzter Zug - keine Karten mehr zum Weitergeben");
            }
        }

        System.out.println("--- Runde " + rundenNummer + " abgeschlossen ---\n");
    }

    public void gebeKartenWeiter() {
        System.out.println("\n--- Karten weitergeben (an den linken Nachbarn) ---");

        List<Hand> haende = new ArrayList<>();
        for (Spieler s : spielerListe) {
            haende.add(s.getHand());
        }

        for (int i = 0; i < spielerListe.size(); i++) {
            int vonIndex = (i + 1) % spielerListe.size();
            Spieler aktuell = spielerListe.get(i);
            Hand neueHand = new Hand(haende.get(vonIndex).getKarten());
            aktuell.setHand(neueHand);

            System.out.println("  " + aktuell.getBenutzername() +
                    " erhält Karten von " + spielerListe.get(vonIndex).getBenutzername() +
                    " (" + neueHand.getAnzahlKarten() + " Karten)");
        }
        System.out.println("--- Ende Kartenweitergabe ---\n");
    }

    public void naechsteRunde() {
        if (rundeNr < MAX_RUNDEN) {
            rundeNr++;
            System.out.println("\n>>> Gehe zu Runde " + rundeNr + " <<<");
            starteRunde(rundeNr);
        } else {
            System.out.println("\n>>> Alle 3 Runden gespielt <<<");
            beendeSpiel();
        }
    }

    public void beendeSpiel() {
        System.out.println("\n========== SPIELENDE ==========");

        berechnePuddingBonus();

        System.out.println("\n--- ENDPUNKTESTAND ---");
        for (Spieler s : spielerListe) {
            System.out.println("  " + s.getBenutzername() + ": " + s.getPunkte() + " Punkte");
        }

        gewinner = spielerListe.stream()
                .max(Comparator.comparingInt(Spieler::getPunkte))
                .orElse(null);

        if (gewinner != null) {
            gewinner.erhoeheGewonneneSpiele();
            System.out.println("\n🏆 GEWINNER: " + gewinner.getBenutzername() +
                    " mit " + gewinner.getPunkte() + " Punkten 🏆");
        } else {
            System.out.println("\nKein Gewinner ermittelt!");
        }

        istBeendet = true;
        System.out.println("========== SPIEL BEENDET ==========\n");
    }

    private void berechnePuddingBonus() {
        System.out.println("\n--- PUDDING-BONUS ---");

        Map<Spieler, Integer> puddingAnzahl = new HashMap<>();
        for (Spieler s : spielerListe) {
            int anzahl = 0;
            for (Runde r : runden) {
                anzahl += r.getAusgespielteKarten(s).stream()
                        .filter(k -> k.getTyp() == KartenTyp.PUDDING)
                        .count();
            }
            puddingAnzahl.put(s, anzahl);
            System.out.println("  " + s.getBenutzername() + ": " + anzahl + " Pudding(s)");
        }

        int maxPudding = puddingAnzahl.values().stream()
                .max(Integer::compareTo)
                .orElse(0);
        int minPudding = puddingAnzahl.values().stream()
                .min(Integer::compareTo)
                .orElse(0);

        if (maxPudding > 0) {
            for (Map.Entry<Spieler, Integer> entry : puddingAnzahl.entrySet()) {
                if (entry.getValue() == maxPudding) {
                    entry.getKey().addPunkte(6);
                    System.out.println("  +6 Punkte für " + entry.getKey().getBenutzername() +
                            " (meiste Puddings)");
                }
            }

            if (maxPudding != minPudding) {
                for (Map.Entry<Spieler, Integer> entry : puddingAnzahl.entrySet()) {
                    if (entry.getValue() == minPudding) {
                        entry.getKey().addPunkte(-6);
                        System.out.println("  -6 Punkte für " + entry.getKey().getBenutzername() +
                                " (wenigste Puddings)");
                    }
                }
            } else {
                System.out.println("  Alle Spieler haben gleich viele Puddings - kein Malus");
            }
        } else {
            System.out.println("  Keine Puddings gespielt - kein Bonus");
        }
    }

    private void zeigePunktestand() {
        System.out.println("\n--- Punktestand nach Runde " + rundeNr + " ---");
        for (Spieler s : spielerListe) {
            System.out.println("  " + s.getBenutzername() + ": " + s.getPunkte() + " Punkte");
        }
        System.out.println();
    }

    // ============================================================
    // SYNCHRONISATION MIT SESSION
    // ============================================================

    /**
     * Synchronisiert den Spielstatus mit der Session.
     */
    public void updateSessionStatus(SpielSession session) {
        if (session == null) return;

        if (istBeendet) {
            session.setSpielStatus("GAME_END");
            session.setAktuelleRunde(3);
            return;
        }

        if (rundeNr == 0 || runden.isEmpty()) {
            session.setSpielStatus("WAITING");
            return;
        }

        Runde aktuelleRunde = runden.get(rundeNr - 1);
        
        // Runde und Zug aktualisieren
        session.setAktuelleRunde(rundeNr);
        session.setAktuellerZug(aktuelleRunde.getAktuellerZug() + 1);
        session.setMaxZuegeProRunde(aktuelleRunde.getKartenProSpieler());

        if (aktuelleRunde.istBeendet()) {
            session.setSpielStatus("REVEAL");
            System.out.println("Runde " + rundeNr + " beendet! Status: REVEAL");
        } else {
            session.setSpielStatus("WAITING");
        }
    }

    // ============================================================
    // GETTER
    // ============================================================

    public boolean istBeendet() { return istBeendet; }
    public Spieler getGewinner() { return gewinner; }
    public List<Spieler> getSpielerListe() { return new ArrayList<>(spielerListe); }
    public int getRundeNr() { return rundeNr; }
    public List<Runde> getRunden() { return new ArrayList<>(runden); }
    public String getSpielId() { return spielId; }
    public KartenDeck getDeck() { return deck; }
    public Map<Spieler, List<Karte>> getKartenHaende() {
        Map<Spieler, List<Karte>> kopie = new HashMap<>();
        for (Spieler s : spielerListe) {
            kopie.put(s, new ArrayList<>(s.getHand().getKarten()));
        }
        return kopie;
    }
    public List<Karte> getKartenFuerSpieler(Spieler spieler) {
        return spieler.getHand().getKarten();
    }
}
