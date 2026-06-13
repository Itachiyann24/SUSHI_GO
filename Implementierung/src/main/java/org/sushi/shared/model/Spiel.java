package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.karten.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Hauptklasse für ein komplettes Sushi Go! Spiel
 * Verwaltet 3 Runden und den Gesamtsieger
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class Spiel {

    public static final int MAX_RUNDEN = 3;

    private int rundeNr;
    private int dauer;
    private List<Spieler> spielerListe;
    private Map<Spieler, List<Karte>> kartenHaende;
    private List<Karte> ausgespielteKarte;
    private int punkteStand;

    // NEUE ATTRIBUTE
    private final String spielId;
    private final List<Runde> runden;
    private boolean istBeendet;
    private Spieler gewinner;
    private KartenDeck deck;  // NEU: Kartendeck für das Spiel

    /**
     * Konstruktor für ein neues Spiel
     *
     * @param spieler Liste der Spieler (2-5 Spieler)
     */
    public Spiel(List<Spieler> spieler) {
        this.spielId = UUID.randomUUID().toString();
        this.spielerListe = new ArrayList<>(spieler);
        this.runden = new ArrayList<>();
        this.rundeNr = 0;
        this.istBeendet = false;
        this.punkteStand = 0;
        this.deck = new KartenDeck();  // NEU: Deck initialisieren

        // Punkte aller Spieler zurücksetzen
        for (Spieler s : this.spielerListe) {
            s.setPunkte(0);
        }
    }

    /**
     * Startet das Spiel
     */
    public void starteSpiel() {
        System.out.println("\n=== SPIEL STARTET MIT " + spielerListe.size() + " SPIELERN ===");

        // 3 Runden erstellen
        for (int i = 1; i <= MAX_RUNDEN; i++) {
            runden.add(new Runde(i, spielerListe));
        }

        // Erste Runde starten
        starteRunde(1);
    }

    /**
     * Startet eine bestimmte Runde
     *
     * @param rundenNummer Die Nummer der Runde (1-3)
     */
    public void starteRunde(int rundenNummer) {
        this.rundeNr = rundenNummer;
        System.out.println("\n========== RUNDE " + rundenNummer + " ==========");

        // Karten für diese Runde verteilen
        verteileKarten(rundenNummer);

        // Runde spielen (Züge machen)
        spieleRunde(rundenNummer);

        // Runde auswerten
        Runde runde = runden.get(rundenNummer - 1);
        runde.werteRundeAus();
    }

    /**
     * Verteilt die Karten für eine Runde an alle Spieler
     *
     * @param rundenNummer Nummer der Runde
     */
    private void verteileKarten(int rundenNummer) {
        int kartenProSpieler = getKartenAnzahlProSpieler();
        System.out.println("Verteile " + kartenProSpieler + " Karten pro Spieler");

        // GEÄNDERT: Neues Deck erstellen und mischen
        deck = new KartenDeck();
        deck.mischen();
        System.out.println("Deck wurde gemischt mit " + deck.getAnzahlKarten() + " Karten");

        // Karten an jeden Spieler verteilen
        for (Spieler s : spielerListe) {
            List<Karte> handKarten = deck.zieheKarten(kartenProSpieler);
            Hand hand = new Hand(handKarten);
            s.setHand(hand);
            System.out.println("  " + s.getBenutzername() + " hat " + handKarten.size() + " Karten erhalten");
        }
    }

    /**
     * Spielt eine komplette Runde (alle Züge)
     *
     * @param rundenNummer Nummer der Runde
     */
    private void spieleRunde(int rundenNummer) {
        Runde runde = runden.get(rundenNummer - 1);
        int kartenProSpieler = getKartenAnzahlProSpieler();

        for (int zug = 1; zug <= kartenProSpieler; zug++) {
            System.out.println("\n--- Zug " + zug + " ---");

            for (Spieler s : spielerListe) {
                if (!s.getHand().isEmpty()) {
                    // TODO: Echte Kartenauswahl durch Spieler/Bot
                    // Vorläufig: Erste Karte nehmen
                    Karte gewaehlteKarte = s.getHand().getKarten().get(0);
                    s.getHand().karteEntfernen(0);
                    runde.karteAusspielen(s, gewaehlteKarte);
                    System.out.println("  " + s.getBenutzername() + " spielt: " + gewaehlteKarte.getName());
                }
            }

            gebeKartenWeiter();
        }
    }

    /**
     * Gibt die restlichen Karten an den linken Nachbarn weiter
     */
    private void gebeKartenWeiter() {
        List<Hand> haende = new ArrayList<>();
        for (Spieler s : spielerListe) {
            haende.add(s.getHand());
        }

        for (int i = 0; i < spielerListe.size(); i++) {
            int vonIndex = (i + 1) % spielerListe.size();
            spielerListe.get(i).setHand(new Hand(haende.get(vonIndex).getKarten()));
        }
    }

    /**
     * Gibt die Anzahl der Karten pro Spieler zurück
     */
    private int getKartenAnzahlProSpieler() {
        switch (spielerListe.size()) {
            case 2: return 10;
            case 3: return 9;
            case 4: return 8;
            case 5: return 7;
            default: return 8;
        }
    }

    /**
     * Geht zur nächsten Runde
     */
    public void naechsteRunde() {
        if (rundeNr < MAX_RUNDEN) {
            rundeNr++;
            starteRunde(rundeNr);
        } else {
            beendeSpiel();
        }
    }

    /**
     * Beendet das Spiel und berechnet den Pudding-Bonus
     */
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

        // Gewinner in der Bestenliste aktualisieren
        if (gewinner != null) {
            gewinner.erhoeheGewonneneSpiele();  // ✅ CORRECT : utilise la méthode
            System.out.println("\n🏆 GEWINNER: " + gewinner.getBenutzername() + " mit " + gewinner.getPunkte() + " Punkten 🏆");
        }

        istBeendet = true;
    }

    /**
     * Berechnet den Pudding-Bonus am Spielende
     */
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
            System.out.println("  " + s.getBenutzername() + ": " + anzahl + " Pudding");
        }

        int maxPudding = puddingAnzahl.values().stream().max(Integer::compareTo).orElse(0);
        int minPudding = puddingAnzahl.values().stream().min(Integer::compareTo).orElse(0);

        if (maxPudding > 0) {
            for (Map.Entry<Spieler, Integer> entry : puddingAnzahl.entrySet()) {
                if (entry.getValue() == maxPudding) {
                    entry.getKey().addPunkte(6);
                    System.out.println("  +6 Punkte für " + entry.getKey().getBenutzername());
                }
            }

            if (maxPudding != minPudding) {
                for (Map.Entry<Spieler, Integer> entry : puddingAnzahl.entrySet()) {
                    if (entry.getValue() == minPudding) {
                        entry.getKey().addPunkte(-6);
                        System.out.println("  -6 Punkte für " + entry.getKey().getBenutzername());
                    }
                }
            }
        }
    }

    // ========== GETTER ==========

    public boolean istBeendet() {
        return istBeendet;
    }

    public Spieler getGewinner() {
        return gewinner;
    }

    public List<Spieler> getSpielerListe() {
        return new ArrayList<>(spielerListe);
    }

    public int getRundeNr() {
        return rundeNr;
    }

    public List<Runde> getRunden() {
        return new ArrayList<>(runden);
    }

    public String getSpielId() {
        return spielId;
    }

    public KartenDeck getDeck() {
        return deck;
    }
}