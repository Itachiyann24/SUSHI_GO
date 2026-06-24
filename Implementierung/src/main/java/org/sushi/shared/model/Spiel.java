package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.karten.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Hauptklasse für ein komplettes Sushi Go! Spiel.
 * Verwaltet 3 Runden und den Gesamtsieger.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class Spiel {

    /** Maximale Anzahl der Runden pro Spiel (3 Runden) */
    public static final int MAX_RUNDEN = 3;

    /** Aktuelle Rundennummer (1, 2 oder 3) */
    private int rundeNr;

    /** Liste aller Spieler in diesem Spiel */
    private List<Spieler> spielerListe;

    /** Map von Spieler zu seinen Kartenhänden (für Debugging) */
    private Map<Spieler, List<Karte>> kartenHaende;

    /** Aktueller Punktestand (wird für die Anzeige verwendet) */
    private int punkteStand;

    /** Eindeutige ID des Spiels (UUID) */
    private final String spielId;

    /** Liste aller Runden in diesem Spiel */
    private final List<Runde> runden;

    /** Flag, ob das Spiel beendet ist */
    private boolean istBeendet;

    /** Der Gewinner des Spiels (null, wenn noch nicht beendet) */
    private Spieler gewinner;

    /** Das Kartendeck für die aktuelle Runde (EIN Deck für ALLE Spieler) */
    private KartenDeck deck;

    /**
     * Konstruktor für ein neues Spiel.
     * Initialisiert die Spielerliste und bereitet die Runden vor.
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
        this.deck = null;  // Deck wird bei jeder Runde neu erstellt
        this.kartenHaende = new HashMap<>();

        // Punkte aller Spieler zurücksetzen (für einen sauberen Start)
        for (Spieler s : this.spielerListe) {
            s.setPunkte(0);
        }

        System.out.println("Neues Spiel erstellt mit " + spieler.size() + " Spielern");
    }

    /**
     * Startet das Spiel.
     * Erstellt 3 Runden und startet die erste Runde.
     */
    public void starteSpiel() {
        System.out.println("\n=== SPIEL STARTET MIT " + spielerListe.size() + " SPIELERN ===");

        // 3 Runden für das Spiel erstellen
        for (int i = 1; i <= MAX_RUNDEN; i++) {
            runden.add(new Runde(i, spielerListe));
            System.out.println("Runde " + i + " wurde erstellt");
        }

        // Erste Runde starten
        starteRunde(1);
    }

    /**
     * Startet eine bestimmte Runde.
     * Verteilt die Karten, spielt die Runde und wertet sie aus.
     *
     * @param rundenNummer Die Nummer der Runde (1-3)
     */
    public void starteRunde(int rundenNummer) {
        this.rundeNr = rundenNummer;
        System.out.println("\n========== RUNDE " + rundenNummer + " ==========");

        // 1. Karten für diese Runde verteilen
        verteileKarten(rundenNummer);

        // 2. Runde spielen (alle Züge ausführen)
        spieleRunde(rundenNummer);

        // 3. Runde auswerten (Punkte berechnen)
        Runde runde = runden.get(rundenNummer - 1);
        runde.werteRundeAus();

        // 4. Punktestand nach der Runde anzeigen
        zeigePunktestand();
    }

    /**
     * Verteilt die Karten für eine Runde an alle Spieler.
     * WICHTIG: Es wird NUR EIN Deck erstellt, aus dem ALLE Spieler ziehen.
     * Dadurch erhalten alle Spieler unterschiedliche Karten.
     *
     * @param rundenNummer Die Nummer der aktuellen Runde
     */
    private void verteileKarten(int rundenNummer) {
        int kartenProSpieler = getKartenAnzahlProSpieler();
        int totalBenötigt = kartenProSpieler * spielerListe.size();

        System.out.println("\n--- Kartenverteilung für Runde " + rundenNummer + " ---");
        System.out.println("Karten pro Spieler: " + kartenProSpieler);
        System.out.println("Anzahl Spieler: " + spielerListe.size());
        System.out.println("Benötigte Karten insgesamt: " + totalBenötigt);

        // EIN EINZIGES Deck für ALLE Spieler erstellen
        deck = new KartenDeck();
        deck.mischen();
        System.out.println("Deck erstellt und gemischt mit " + deck.getAnzahlKarten() + " Karten");

        // Jeder Spieler zieht seine Karten aus dem GLEICHEN Deck
        // Dadurch erhalten alle Spieler unterschiedliche Karten
        for (Spieler s : spielerListe) {
            // Karten aus dem gemeinsamen Deck ziehen
            List<Karte> handKarten = deck.zieheKarten(kartenProSpieler);
            Hand hand = new Hand(handKarten);
            s.setHand(hand);

            System.out.println("  " + s.getBenutzername() + " hat " + handKarten.size() + " Karten erhalten");

            // DEBUG: Gezogene Karten anzeigen (für Tests)
            System.out.print("    Karten: ");
            for (Karte k : handKarten) {
                System.out.print(k.getName() + ", ");
            }
            System.out.println();
        }

        // Prüfen, ob noch Karten im Deck übrig sind
        System.out.println("Verbleibende Karten im Deck: " + deck.getAnzahlKarten());
        System.out.println("--- Ende Kartenverteilung ---\n");

        // Verifizierung der Kartenverteilung (optional)
        // verifiziereKartenverteilung();
    }

    /**
     * Gibt die Anzahl der Karten pro Spieler zurück.
     * Die Anzahl hängt von der Anzahl der Spieler ab (2-5).
     * Laut Sushi Go! Regeln:
     * - 2 Spieler: 10 Karten
     * - 3 Spieler: 9 Karten
     * - 4 Spieler: 8 Karten
     * - 5 Spieler: 7 Karten
     *
     * @return Anzahl der Karten pro Spieler
     */
    public int getKartenAnzahlProSpieler() {
        switch (spielerListe.size()) {
            case 2: return 10;
            case 3: return 9;
            case 4: return 8;
            case 5: return 7;
            default: return 8;  // Fallback für ungültige Spieleranzahl
        }
    }

    /**
     * Spielt eine komplette Runde (alle Züge).
     * Jeder Zug besteht aus:
     * 1. Jeder Spieler wählt eine Karte
     * 2. Die Karten werden aufgedeckt (in der Runde gespeichert)
     * 3. Die restlichen Karten werden an den linken Nachbarn weitergegeben
     *
     * @param rundenNummer Nummer der aktuellen Runde
     */
    private void spieleRunde(int rundenNummer) {
        Runde runde = runden.get(rundenNummer - 1);
        int kartenProSpieler = getKartenAnzahlProSpieler();

        System.out.println("\n--- Starte Runde " + rundenNummer + " mit " + kartenProSpieler + " Zügen ---");

        // Alle Züge der Runde durchlaufen
        for (int zug = 1; zug <= kartenProSpieler; zug++) {
            System.out.println("\n--- Zug " + zug + " von " + kartenProSpieler + " ---");

            // Jeder Spieler wählt eine Karte aus seiner Hand
            for (Spieler s : spielerListe) {
                if (!s.getHand().isEmpty()) {
                    // TODO: Hier wird später die echte Kartenauswahl durch den Spieler/Bot implementiert
                    // Vorläufig: Nimm die erste Karte der Hand (für Tests)
                    Karte gewaehlteKarte = s.getHand().getKarten().get(0);
                    s.getHand().karteEntfernen(0);
                    runde.karteAusspielen(s, gewaehlteKarte);
                    System.out.println("  " + s.getBenutzername() + " spielt: " + gewaehlteKarte.getName());
                } else {
                    System.out.println("  " + s.getBenutzername() + " hat keine Karten mehr!");
                }
            }

            // Karten weitergeben (nur wenn noch Karten vorhanden sind)
            // Nach dem letzten Zug gibt es keine Karten mehr zum Weitergeben
            if (zug < kartenProSpieler) {
                gebeKartenWeiter();
            } else {
                System.out.println("  Letzter Zug - keine Karten mehr zum Weitergeben");
            }
        }

        System.out.println("--- Runde " + rundenNummer + " abgeschlossen ---\n");
    }

    /**
     * Gibt die restlichen Karten an den linken Nachbarn weiter.
     * Jeder Spieler gibt seine verbleibenden Karten an den Spieler links von sich.
     * Das ist eine Kernmechanik von Sushi Go!
     */
    public void gebeKartenWeiter() {
        System.out.println("\n--- Karten weitergeben (an den linken Nachbarn) ---");

        // 1. Aktuelle Hände aller Spieler sichern
        List<Hand> haende = new ArrayList<>();
        for (Spieler s : spielerListe) {
            haende.add(s.getHand());
        }

        // 2. Jeder Spieler bekommt die Karten des linken Nachbarn
        //    Spieler i bekommt die Karten von Spieler (i+1) % n
        //    Das bedeutet: Karten werden im Uhrzeigersinn weitergereicht
        for (int i = 0; i < spielerListe.size(); i++) {
            int vonIndex = (i + 1) % spielerListe.size();  // Linker Nachbar
            Spieler aktuell = spielerListe.get(i);
            Hand neueHand = new Hand(haende.get(vonIndex).getKarten());
            aktuell.setHand(neueHand);

            System.out.println("  " + aktuell.getBenutzername() +
                    " erhält Karten von " + spielerListe.get(vonIndex).getBenutzername() +
                    " (" + neueHand.getAnzahlKarten() + " Karten)");
        }
        System.out.println("--- Ende Kartenweitergabe ---\n");
    }

    /**
     * Geht zur nächsten Runde über.
     * Wenn alle 3 Runden gespielt sind, wird das Spiel beendet.
     */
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

    /**
     * Beendet das Spiel und berechnet den Pudding-Bonus.
     * Der Spieler mit den meisten Puddings erhält +6 Punkte,
     * der Spieler mit den wenigsten Puddings erhält -6 Punkte.
     * Anschließend wird der Gesamtsieger ermittelt.
     */
    public void beendeSpiel() {
        System.out.println("\n========== SPIELENDE ==========");

        // 1. Pudding-Bonus berechnen
        berechnePuddingBonus();

        // 2. Endpunktestand anzeigen
        System.out.println("\n--- ENDPUNKTESTAND ---");
        for (Spieler s : spielerListe) {
            System.out.println("  " + s.getBenutzername() + ": " + s.getPunkte() + " Punkte");
        }

        // 3. Sieger ermitteln (Spieler mit den meisten Punkten)
        gewinner = spielerListe.stream()
                .max(Comparator.comparingInt(Spieler::getPunkte))
                .orElse(null);

        // 4. Sieg erfassen
        if (gewinner != null) {
            // Anzahl der gewonnenen Spiele für den Sieger erhöhen
            gewinner.erhoeheGewonneneSpiele();
            System.out.println("\n🏆 GEWINNER: " + gewinner.getBenutzername() +
                    " mit " + gewinner.getPunkte() + " Punkten 🏆");
        } else {
            System.out.println("\nKein Gewinner ermittelt!");
        }

        istBeendet = true;
        System.out.println("========== SPIEL BEENDET ==========\n");
    }

    /**
     * Berechnet den Pudding-Bonus am Spielende.
     * Regel: Der Spieler mit den meisten Puddings bekommt +6 Punkte,
     * der Spieler mit den wenigsten Puddings bekommt -6 Punkte.
     */
    private void berechnePuddingBonus() {
        System.out.println("\n--- PUDDING-BONUS ---");

        // 1. Pudding-Anzahl pro Spieler sammeln
        Map<Spieler, Integer> puddingAnzahl = new HashMap<>();
        for (Spieler s : spielerListe) {
            int anzahl = 0;
            // Alle Runden durchgehen und Puddings zählen
            for (Runde r : runden) {
                anzahl += r.getAusgespielteKarten(s).stream()
                        .filter(k -> k.getTyp() == KartenTyp.PUDDING)
                        .count();
            }
            puddingAnzahl.put(s, anzahl);
            System.out.println("  " + s.getBenutzername() + ": " + anzahl + " Pudding(s)");
        }

        // 2. Maximum und Minimum finden
        int maxPudding = puddingAnzahl.values().stream()
                .max(Integer::compareTo)
                .orElse(0);
        int minPudding = puddingAnzahl.values().stream()
                .min(Integer::compareTo)
                .orElse(0);

        // 3. Bonus verteilen (wenn überhaupt Puddings gespielt wurden)
        if (maxPudding > 0) {
            // +6 Punkte für die meisten Puddings
            for (Map.Entry<Spieler, Integer> entry : puddingAnzahl.entrySet()) {
                if (entry.getValue() == maxPudding) {
                    entry.getKey().addPunkte(6);
                    System.out.println("  +6 Punkte für " + entry.getKey().getBenutzername() +
                            " (meiste Puddings)");
                }
            }

            // -6 Punkte für die wenigsten Puddings (nur wenn nicht alle gleich sind)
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

    /**
     * Zeigt den aktuellen Punktestand aller Spieler an.
     * Wird nach jeder Runde aufgerufen.
     */
    private void zeigePunktestand() {
        System.out.println("\n--- Punktestand nach Runde " + rundeNr + " ---");
        for (Spieler s : spielerListe) {
            System.out.println("  " + s.getBenutzername() + ": " + s.getPunkte() + " Punkte");
        }
        System.out.println();
    }

    /**
     * Verifiziert die Kartenverteilung nach der Distribution.
     * Prüft ob alle Spieler unterschiedliche Karten haben.
     */
    private void verifiziereKartenverteilung() {
        System.out.println("\n--- VERIFIZIERUNG DER KARTENVERTEILUNG ---");

        // Alle Karten aller Spieler sammeln
        Map<String, Set<String>> spielerKarten = new HashMap<>();
        for (Spieler s : spielerListe) {
            Set<String> kartenSet = new HashSet<>();
            for (Karte k : s.getHand().getKarten()) {
                kartenSet.add(k.getName());
            }
            spielerKarten.put(s.getBenutzername(), kartenSet);
            System.out.println("  " + s.getBenutzername() + ": " + kartenSet.size() + " unterschiedliche Karten");
        }

        // Prüfen ob alle Spieler unterschiedliche Karten haben
        List<String> namen = new ArrayList<>(spielerKarten.keySet());
        boolean alleUnterschiedlich = true;

        for (int i = 0; i < namen.size(); i++) {
            for (int j = i + 1; j < namen.size(); j++) {
                String name1 = namen.get(i);
                String name2 = namen.get(j);
                Set<String> karten1 = spielerKarten.get(name1);
                Set<String> karten2 = spielerKarten.get(name2);

                if (karten1.equals(karten2)) {
                    System.out.println("  FEHLER: " + name1 + " und " + name2 + " haben IDENTISCHE Karten!");
                    alleUnterschiedlich = false;
                } else {
                    Set<String> gemeinsame = new HashSet<>(karten1);
                    gemeinsame.retainAll(karten2);
                    System.out.println("  " + name1 + " und " + name2 + " haben " +
                            gemeinsame.size() + " gemeinsame Karten (OK)");
                }
            }
        }

        if (alleUnterschiedlich) {
            System.out.println("  VERIFIZIERUNG BESTANDEN: Alle Spieler haben unterschiedliche Karten.");
        } else {
            System.out.println("  VERIFIZIERUNG FEHLGESCHLAGEN!");
        }
        System.out.println("--- Ende Verifizierung ---\n");
    }

    /**
     * Gibt die Karten eines Spielers zurück.
     *
     * @param spieler Der Spieler
     * @return Liste der Karten des Spielers
     */
    public List<Karte> getKartenFuerSpieler(Spieler spieler) {
        return spieler.getHand().getKarten();
    }

    // ============================================================
    // GETTER
    // ============================================================

    /**
     * Prüft, ob das Spiel beendet ist.
     *
     * @return true, wenn das Spiel beendet ist
     */
    public boolean istBeendet() {
        return istBeendet;
    }

    /**
     * Gibt den Gewinner des Spiels zurück.
     *
     * @return Der Gewinner oder null, wenn das Spiel noch nicht beendet ist
     */
    public Spieler getGewinner() {
        return gewinner;
    }

    /**
     * Gibt eine Kopie der Spielerliste zurück.
     *
     * @return Liste aller Spieler
     */
    public List<Spieler> getSpielerListe() {
        return new ArrayList<>(spielerListe);
    }

    /**
     * Gibt die aktuelle Rundennummer zurück.
     *
     * @return Die aktuelle Runde (1, 2 oder 3)
     */
    public int getRundeNr() {
        return rundeNr;
    }

    /**
     * Gibt eine Kopie der Rundenliste zurück.
     *
     * @return Liste aller Runden
     */
    public List<Runde> getRunden() {
        return new ArrayList<>(runden);
    }

    /**
     * Gibt die eindeutige Spiel-ID zurück.
     *
     * @return Die Spiel-ID (UUID)
     */
    public String getSpielId() {
        return spielId;
    }

    /**
     * Gibt das aktuelle Kartendeck zurück.
     *
     * @return Das Kartendeck oder null, wenn noch kein Deck erstellt wurde
     */
    public KartenDeck getDeck() {
        return deck;
    }

    /**
     * Gibt die Map der Kartenhände zurück (für Debugging).
     *
     * @return Map von Spieler zu Kartenliste
     */
    public Map<Spieler, List<Karte>> getKartenHaende() {
        Map<Spieler, List<Karte>> kopie = new HashMap<>();
        for (Spieler s : spielerListe) {
            kopie.put(s, new ArrayList<>(s.getHand().getKarten()));
        }
        return kopie;
    }
}