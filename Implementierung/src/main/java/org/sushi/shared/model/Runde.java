package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.karten.*;
import org.sushi.server.logic.Kartenweitergabe;  // NEU

import java.util.*;
import java.util.stream.Collectors;

/**
 * Verwaltung einer einzelnen Runde im Sushi Go! Spiel
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class Runde {

    private final int rundenNummer;
    private final List<Spieler> spieler;
    private final Map<Spieler, List<Karte>> ausgespielteKarten;
    private boolean istBeendet;
    private int aktuellerZug;
    private int kartenProSpieler;

    /**
     * Konstruktor für eine neue Runde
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

        // Initialisiere die Map für jeden Spieler
        for (Spieler s : spieler) {
            ausgespielteKarten.put(s, new ArrayList<>());
        }
    }

    /**
     * Gibt die Anzahl der Karten pro Spieler zurück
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
     * Führt einen Zug in der Runde aus.
     * Jeder Spieler wählt eine Karte, dann werden die Karten weitergegeben.
     *
     * @param kartenweitergabe Die Instanz für die Kartenweitergabe
     * @return true wenn die Runde beendet ist (keine Karten mehr)
     */
    public boolean spieleZug(Kartenweitergabe kartenweitergabe) {
        System.out.println("\n--- Zug " + (aktuellerZug + 1) + " ---");

        // 1. Jeder Spieler wählt eine Karte (wird vom Client gesteuert)
        // TODO: Warten auf alle Spieler

        // 2. Karten weitergeben (wenn noch Karten übrig)
        if (!istRundeBeendet() && aktuellerZug < kartenProSpieler - 1) {
            kartenweitergabe.gebeKartenWeiter(spieler);
            aktuellerZug++;
        } else if (aktuellerZug >= kartenProSpieler - 1) {
            // Letzter Zug -> keine Weitergabe mehr
            aktuellerZug++;
        }

        // Prüfen ob die Runde beendet ist
        if (istRundeBeendet()) {
            istBeendet = true;
            System.out.println("Runde " + rundenNummer + " ist beendet!");
        }

        return istRundeBeendet();
    }

    /**
     * Prüft ob die Runde beendet ist (alle Karten gespielt).
     *
     * @return true wenn keine Karten mehr in den Händen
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
     * Prüft ob alle Spieler ihre Karte gewählt haben für den aktuellen Zug.
     *
     * @return true wenn alle Spieler gewählt haben
     */
    public boolean alleSpielerHabenGewaehlt() {
        for (Spieler s : spieler) {
            // Prüfen ob der Spieler für diesen Zug eine Karte gespielt hat
            List<Karte> karten = ausgespielteKarten.get(s);
            if (karten.size() <= aktuellerZug) {
                return false;
            }
        }
        return true;
    }

    /**
     * Fügt die ausgespielte Karte eines Spielers hinzu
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
     * Wertet die Runde aus und berechnet die Punkte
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
     * Berechnet Punkte für Tempura (5 Punkte für 2 Karten)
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
                System.out.println("  " + s.getBenutzername() + " erhält " + punkte + " Punkte für Tempura");
            }
        }
    }

    /**
     * Berechnet Punkte für Sashimi (10 Punkte für 3 Karten)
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
                System.out.println("  " + s.getBenutzername() + " erhält " + punkte + " Punkte für Sashimi");
            }
        }
    }

    /**
     * Berechnet Punkte für Nigiri (mit Wasabi-Bonus)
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
                System.out.println("  " + s.getBenutzername() + " erhält insgesamt " + punkte + " Punkte für Nigiri");
            }
        }
    }

    /**
     * Berechnet Punkte für Teigtaschen (1,3,6,10,15)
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
                System.out.println("  " + s.getBenutzername() + " erhält " + punkte + " Punkte für " + anzahl + " Teigtasche(n)");
            }
        }
    }

    /**
     * Berechnet Punkte für Maki (6/3 Punkte für meiste/zweitmeiste Rollen)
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
            System.out.println("  " + s.getBenutzername() + " erhält " + punkteErster + " Punkte für Maki (1. Platz mit " + maxRollen + " Rollen)");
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
                    System.out.println("  " + s.getBenutzername() + " erhält " + punkteZweiter + " Punkte für Maki (2. Platz mit " + zweiteRollen + " Rollen)");
                }
            }
        }
    }

    /**
     * Zeigt den aktuellen Punktestand aller Spieler an
     */
    private void zeigePunktestand() {
        System.out.println("\n--- Punktestand nach Runde " + rundenNummer + " ---");
        for (Spieler s : spieler) {
            System.out.println("  " + s.getBenutzername() + ": " + s.getPunkte() + " Punkte");
        }
    }

    /**
     * Gibt die ausgespielten Karten eines Spielers zurück
     *
     * @param spieler Der Spieler
     * @return Liste der ausgespielten Karten
     */
    public List<Karte> getAusgespielteKarten(Spieler spieler) {
        return new ArrayList<>(ausgespielteKarten.getOrDefault(spieler, new ArrayList<>()));
    }

    /**
     * Gibt alle ausgespielten Karten aller Spieler zurück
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

    public boolean istBeendet() {
        return istBeendet;
    }

    public int getRundenNummer() {
        return rundenNummer;
    }

    public int getAktuellerZug() {
        return aktuellerZug;
    }

    public void naechsterZug() {
        aktuellerZug++;
    }

    public int getKartenProSpieler() {
        return kartenProSpieler;
    }

    public List<Spieler> getSpieler() {
        return new ArrayList<>(spieler);
    }

    @Override
    public String toString() {
        return "Runde " + rundenNummer + " mit " + spieler.size() + " Spielern";
    }
}