package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.karten.*;
import org.sushi.server.logic.Kartenweitergabe;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Verwaltung einer einzelnen Runde im Sushi Go! Spiel.
 * <p>
 * Diese Klasse repraesentiert eine Runde im Spiel und verwaltet den
 * Ablauf der Runde, einschliesslich der Kartenauswahl, der Kartenweitergabe
 * und der Punkteberechnung am Ende der Runde.
 * </p>
 * <p>
 * Eine Runde besteht aus mehreren Zuegen, in denen die Spieler jeweils
 * eine Karte auswaehlen. Die Karten werden dann an den linken Nachbarn
 * weitergegeben, bis alle Karten gespielt sind.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 2.0
 * @see Spieler
 * @see Karte
 * @see Kartenweitergabe
 * @see org.sushi.server.logic.PunkteBerechnung
 */
public class Runde {

    private final int rundenNummer;
    private final List<Spieler> spieler;
    private final Map<Spieler, List<Karte>> ausgespielteKarten;
    private boolean istBeendet;
    private int aktuellerZug;
    private int kartenProSpieler;

    /**
     * Konstruktor fuer eine neue Runde.
     *
     * @param rundenNummer Die Nummer der Runde (1, 2 oder 3)
     * @param spieler Liste der Spieler in dieser Runde
     */
    public Runde(int rundenNummer, List<Spieler> spieler) {
        this.rundenNummer = rundenNummer;
        this.spieler = new ArrayList<>(spieler);
        this.ausgespielteKarten = new HashMap<>();
        this.istBeendet = false;
        this.aktuellerZug = 0;
        this.kartenProSpieler = getKartenAnzahlProSpieler();

        // Initialisiere die Map fuer jeden Spieler
        for (Spieler s : spieler) {
            ausgespielteKarten.put(s, new ArrayList<>());
        }
    }

    /**
     * Gibt die Anzahl der Karten pro Spieler zurueck.
     *
     * @return Die Anzahl der Karten pro Spieler
     */
    private int getKartenAnzahlProSpieler() {
        switch (spieler.size()) {
            case 2: return 10;
            case 3: return 9;
            case 4: return 8;
            case 5: return 7;
            default: return 8;
        }
    }

    /**
     * Fuehrt einen Zug in der Runde aus.
     * <p>
     * Jeder Spieler waehlt eine Karte, dann werden die Karten weitergegeben.
     * </p>
     *
     * @param kartenweitergabe Die Instanz fuer die Kartenweitergabe
     * @return true wenn die Runde beendet ist (keine Karten mehr)
     */
    public boolean spieleZug(Kartenweitergabe kartenweitergabe) {
        System.out.println("\n--- Zug " + (aktuellerZug + 1) + " ---");

        // 1. Jeder Spieler waehlt eine Karte (wird vom Client gesteuert)
        // TODO: Warten auf alle Spieler

        // 2. Karten weitergeben (wenn noch Karten uebrig)
        if (!istRundeBeendet() && aktuellerZug < kartenProSpieler - 1) {
            kartenweitergabe.gebeKartenWeiter(spieler);
            aktuellerZug++;
        } else if (aktuellerZug >= kartenProSpieler - 1) {
            // Letzter Zug -> keine Weitergabe mehr
            aktuellerZug++;
        }

        // Pruefen ob die Runde beendet ist
        if (istRundeBeendet()) {
            istBeendet = true;
            System.out.println("Runde " + rundenNummer + " ist beendet!");
        }

        return istRundeBeendet();
    }

    /**
     * Prueft ob die Runde beendet ist (alle Karten gespielt).
     *
     * @return true wenn keine Karten mehr in den Haenden
     */
    public boolean istRundeBeendet() {
        for (Spieler s : spieler) {
            if (!s.getHand().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Prueft ob alle Spieler ihre Karte gewaehlt haben fuer den aktuellen Zug.
     *
     * @return true wenn alle Spieler gewaehlt haben
     */
    public boolean alleSpielerHabenGewaehlt() {
        for (Spieler s : spieler) {
            // Pruefen ob der Spieler fuer diesen Zug eine Karte gespielt hat
            List<Karte> karten = ausgespielteKarten.get(s);
            if (karten.size() <= aktuellerZug) {
                return false;
            }
        }
        return true;
    }

    /**
     * Fuegt die ausgespielte Karte eines Spielers hinzu.
     *
     * @param spieler Der Spieler
     * @param karte Die ausgespielte Karte
     */
    public void karteAusspielen(Spieler spieler, Karte karte) {
        if (!ausgespielteKarten.containsKey(spieler)) {
            ausgespielteKarten.put(spieler, new ArrayList<>());
        }
        ausgespielteKarten.get(spieler).add(karte);
        System.out.println("  " + spieler.getBenutzername() + " spielt: " + karte.getName());
    }

    /**
     * Wertet die Runde aus und berechnet die Punkte.
     */
    public void werteRundeAus() {
        System.out.println("\n=== Wertung Runde " + rundenNummer + " ===");

        berechneTempuraPunkte();
        berechneSashimiPunkte();
        berechneNigiriPunkte();
        berechneTeigtaschenPunkte();
        berechneMakiPunkte();

        // Zeige Punktestand nach der Runde
        zeigePunktestand();

        istBeendet = true;
    }

    /**
     * Berechnet Punkte fuer Tempura (5 Punkte fuer 2 Karten).
     */
    private void berechneTempuraPunkte() {
        for (Spieler s : spieler) {
            List<Karte> karten = ausgespielteKarten.get(s);
            long tempuraAnzahl = karten.stream()
                    .filter(k -> k.getTyp() == KartenTyp.TEMPURA)
                    .count();

            int punkte = (int) (tempuraAnzahl / 2) * 5;
            if (punkte > 0) {
                s.addPunkte(punkte);
                System.out.println("  " + s.getBenutzername() + " erhaelt " + punkte + " Punkte fuer Tempura");
            }
        }
    }

    /**
     * Berechnet Punkte fuer Sashimi (10 Punkte fuer 3 Karten).
     */
    private void berechneSashimiPunkte() {
        for (Spieler s : spieler) {
            List<Karte> karten = ausgespielteKarten.get(s);
            long sashimiAnzahl = karten.stream()
                    .filter(k -> k.getTyp() == KartenTyp.SASHIMI)
                    .count();

            int punkte = (int) (sashimiAnzahl / 3) * 10;
            if (punkte > 0) {
                s.addPunkte(punkte);
                System.out.println("  " + s.getBenutzername() + " erhaelt " + punkte + " Punkte fuer Sashimi");
            }
        }
    }

    /**
     * Berechnet Punkte fuer Nigiri (mit Wasabi-Bonus).
     */
    private void berechneNigiriPunkte() {
        for (Spieler s : spieler) {
            List<Karte> karten = ausgespielteKarten.get(s);
            boolean wasabiAktiv = false;
            int punkte = 0;

            for (Karte karte : karten) {
                if (karte.getTyp() == KartenTyp.WASABI) {
                    wasabiAktiv = true;
                    System.out.println("  " + s.getBenutzername() + " aktiviert Wasabi");
                } else if (karte.getTyp() == KartenTyp.NIGIRI) {
                    Nigiri nigiri = (Nigiri) karte;
                    int nigiriPunkte = nigiri.berechnePunkte(s);
                    if (wasabiAktiv) {
                        nigiriPunkte *= 3;
                        wasabiAktiv = false;
                        System.out.println("  " + s.getBenutzername() + " spielt " + nigiri.getName() + " mit Wasabi: " + nigiriPunkte + " Punkte");
                    } else {
                        System.out.println("  " + s.getBenutzername() + " spielt " + nigiri.getName() + ": " + nigiriPunkte + " Punkte");
                    }
                    punkte += nigiriPunkte;
                }
            }

            if (punkte > 0) {
                s.addPunkte(punkte);
                System.out.println("  " + s.getBenutzername() + " erhaelt insgesamt " + punkte + " Punkte fuer Nigiri");
            }
        }
    }

    /**
     * Berechnet Punkte fuer Teigtaschen (1,3,6,10,15).
     */
    private void berechneTeigtaschenPunkte() {
        int[] punkteProStufe = {0, 1, 3, 6, 10, 15};

        for (Spieler s : spieler) {
            List<Karte> karten = ausgespielteKarten.get(s);
            long anzahl = karten.stream()
                    .filter(k -> k.getTyp() == KartenTyp.TEIGTASCHE)
                    .count();

            int punkte = 0;
            if (anzahl <= 5) {
                punkte = punkteProStufe[(int) anzahl];
            } else {
                punkte = 15;
            }

            if (punkte > 0) {
                s.addPunkte(punkte);
                System.out.println("  " + s.getBenutzername() + " erhaelt " + punkte + " Punkte fuer " + anzahl + " Teigtasche(n)");
            }
        }
    }

    /**
     * Berechnet Punkte fuer Maki (6/3 Punkte fuer meiste/zweitmeiste Rollen).
     */
    private void berechneMakiPunkte() {
        // Maki-Rollen pro Spieler sammeln
        Map<Spieler, Integer> makiRollen = new HashMap<>();
        for (Spieler s : spieler) {
            int rollen = ausgespielteKarten.get(s).stream()
                    .filter(k -> k.getTyp() == KartenTyp.MAKI)
                    .mapToInt(k -> {
                        if (k instanceof Maki) {
                            return ((Maki) k).getRollen();
                        }
                        return 0;
                    })
                    .sum();
            makiRollen.put(s, rollen);
        }

        // Spieler nach Rollen sortieren
        List<Map.Entry<Spieler, Integer>> sortiert = makiRollen.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .collect(Collectors.toList());

        if (sortiert.isEmpty()) return;

        int maxRollen = sortiert.get(0).getValue();
        if (maxRollen == 0) return;

        // Spieler mit den meisten Rollen
        List<Spieler> erstePlatz = sortiert.stream()
                .filter(e -> e.getValue() == maxRollen)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        int punkteErster = 6 / erstePlatz.size();
        for (Spieler s : erstePlatz) {
            s.addPunkte(punkteErster);
            System.out.println("  " + s.getBenutzername() + " erhaelt " + punkteErster + " Punkte fuer Maki (1. Platz mit " + maxRollen + " Rollen)");
        }

        // Zweitmeiste Rollen (nur wenn nicht alle gleich sind)
        if (sortiert.size() > erstePlatz.size()) {
            int zweiteRollen = sortiert.get(erstePlatz.size()).getValue();
            if (zweiteRollen > 0) {
                List<Spieler> zweitePlatz = sortiert.stream()
                        .filter(e -> e.getValue() == zweiteRollen)
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toList());
                int punkteZweiter = 3 / zweitePlatz.size();
                for (Spieler s : zweitePlatz) {
                    s.addPunkte(punkteZweiter);
                    System.out.println("  " + s.getBenutzername() + " erhaelt " + punkteZweiter + " Punkte fuer Maki (2. Platz mit " + zweiteRollen + " Rollen)");
                }
            }
        }
    }

    /**
     * Zeigt den aktuellen Punktestand aller Spieler an.
     */
    private void zeigePunktestand() {
        System.out.println("\n--- Punktestand nach Runde " + rundenNummer + " ---");
        for (Spieler s : spieler) {
            System.out.println("  " + s.getBenutzername() + ": " + s.getPunkte() + " Punkte");
        }
    }

    /**
     * Gibt die ausgespielten Karten eines Spielers zurueck.
     *
     * @param spieler Der Spieler
     * @return Liste der ausgespielten Karten
     */
    public List<Karte> getAusgespielteKarten(Spieler spieler) {
        return new ArrayList<>(ausgespielteKarten.getOrDefault(spieler, new ArrayList<>()));
    }

    /**
     * Gibt alle ausgespielten Karten aller Spieler zurueck.
     *
     * @return Map von Spieler zu ausgespielten Karten
     */
    public Map<Spieler, List<Karte>> getAlleAusgespielteKarten() {
        Map<Spieler, List<Karte>> kopie = new HashMap<>();
        for (Map.Entry<Spieler, List<Karte>> entry : ausgespielteKarten.entrySet()) {
            kopie.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        return kopie;
    }

    /**
     * Prueft, ob die Runde beendet ist.
     *
     * @return true, wenn die Runde beendet ist
     */
    public boolean istBeendet() {
        return istBeendet;
    }

    /**
     * Gibt die Nummer der Runde zurueck.
     *
     * @return Die Runden-Nummer
     */
    public int getRundenNummer() {
        return rundenNummer;
    }

    /**
     * Gibt den aktuellen Zug zurueck.
     *
     * @return Der aktuelle Zug
     */
    public int getAktuellerZug() {
        return aktuellerZug;
    }

    /**
     * Geht zum naechsten Zug ueber.
     */
    public void naechsterZug() {
        aktuellerZug++;
    }

    /**
     * Gibt die Anzahl der Karten pro Spieler zurueck.
     *
     * @return Die Anzahl der Karten pro Spieler
     */
    public int getKartenProSpieler() {
        return kartenProSpieler;
    }

    /**
     * Gibt die Liste der Spieler zurueck.
     *
     * @return Eine Kopie der Spielerliste
     */
    public List<Spieler> getSpieler() {
        return new ArrayList<>(spieler);
    }

    /**
     * Gibt eine String-Repraesentation der Runde zurueck.
     *
     * @return Die String-Repraesentation der Runde
     */
    @Override
    public String toString() {
        return "Runde " + rundenNummer + " mit " + spieler.size() + " Spielern";
    }
}