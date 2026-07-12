package org.sushi.server.logic;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Runde;
import org.sushi.shared.model.Spieler;
import org.sushi.shared.model.karten.Maki;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Berechnung der Punkte fuer eine Runde und das gesamte Spiel.
 * <p>
 * Diese Klasse enthaelt die gesamte Logik zur Punkteberechnung
 * fuer alle Kartentypen in Sushi Go!
 * </p>
 * <p>
 * Folgende Kartentypen werden unterstuetzt:
 * <ul>
 *   <li>Tempura: 5 Punkte fuer 2 Karten</li>
 *   <li>Sashimi: 10 Punkte fuer 3 Karten</li>
 *   <li>Nigiri: 1-3 Punkte je nach Sorte (mit Wasabi-Verdreifachung)</li>
 *   <li>Teigtasche: Progressiv (1,3,6,10,15)</li>
 *   <li>Maki: 6 Punkte fuer die meisten Rollen, 3 fuer die zweitmeisten</li>
 *   <li>Pudding: +6 fuer die meisten, -6 fuer die wenigsten am Spielende</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 2.0 - Vollstaendige Implementierung
 * @see Runde
 * @see Spieler
 * @see Karte
 */
public class PunkteBerechnung {

    /**
     * Wertet eine Runde aus und berechnet die Punkte fuer alle Spieler.
     *
     * @param runde Die auszuwertende Runde
     * @throws IllegalArgumentException wenn die Runde null ist
     */
    public void werteRundeAus(Runde runde) {
        if (runde == null) {
            throw new IllegalArgumentException("Runde darf nicht null sein!");
        }

        List<Spieler> spieler = runde.getSpieler();
        if (spieler == null || spieler.isEmpty()) {
            System.err.println("Keine Spieler in der Runde!");
            return;
        }

        System.out.println("\n=== Wertung Runde " + runde.getRundenNummer() + " ===");

        berechneTempuraPunkte(runde, spieler);
        berechneSashimiPunkte(runde, spieler);
        berechneNigiriPunkte(runde, spieler);
        berechneTeigtaschenPunkte(runde, spieler);
        berechneMakiPunkte(runde, spieler);

        // Zeige Punktestand nach der Runde
        zeigePunktestand(spieler);

        System.out.println("=== Wertung Runde " + runde.getRundenNummer() + " abgeschlossen ===\n");
    }

    /**
     * Berechnet Punkte fuer Tempura (5 Punkte fuer 2 Karten).
     *
     * @param runde Die aktuelle Runde
     * @param spieler Liste der Spieler
     */
    private void berechneTempuraPunkte(Runde runde, List<Spieler> spieler) {
        for (Spieler s : spieler) {
            List<Karte> karten = runde.getAusgespielteKarten(s);
            long tempuraAnzahl = karten.stream()
                    .filter(k -> k.getTyp() == KartenTyp.TEMPURA)
                    .count();

            int punkte = (int) (tempuraAnzahl / 2) * 5;
            if (punkte > 0) {
                s.addPunkte(punkte);
                System.out.println("  " + s.getBenutzername() + " erhaelt " + punkte +
                        " Punkte fuer " + tempuraAnzahl + " Tempura");
            }
        }
    }

    /**
     * Berechnet Punkte fuer Sashimi (10 Punkte fuer 3 Karten).
     *
     * @param runde Die aktuelle Runde
     * @param spieler Liste der Spieler
     */
    private void berechneSashimiPunkte(Runde runde, List<Spieler> spieler) {
        for (Spieler s : spieler) {
            List<Karte> karten = runde.getAusgespielteKarten(s);
            long sashimiAnzahl = karten.stream()
                    .filter(k -> k.getTyp() == KartenTyp.SASHIMI)
                    .count();

            int punkte = (int) (sashimiAnzahl / 3) * 10;
            if (punkte > 0) {
                s.addPunkte(punkte);
                System.out.println("  " + s.getBenutzername() + " erhaelt " + punkte +
                        " Punkte fuer " + sashimiAnzahl + " Sashimi");
            }
        }
    }

    /**
     * Berechnet Punkte fuer Nigiri (mit Wasabi-Bonus).
     * <p>
     * Wasabi verdreifacht den Wert des naechsten Nigiri.
     * </p>
     *
     * @param runde Die aktuelle Runde
     * @param spieler Liste der Spieler
     */
    private void berechneNigiriPunkte(Runde runde, List<Spieler> spieler) {
        for (Spieler s : spieler) {
            List<Karte> karten = runde.getAusgespielteKarten(s);
            boolean wasabiAktiv = false;
            int punkte = 0;

            for (Karte karte : karten) {
                if (karte.getTyp() == KartenTyp.WASABI) {
                    wasabiAktiv = true;
                    System.out.println("  " + s.getBenutzername() + " aktiviert Wasabi");
                } else if (karte.getTyp() == KartenTyp.NIGIRI) {
                    int nigiriPunkte = karte.getWert();
                    if (wasabiAktiv) {
                        nigiriPunkte *= 3;
                        wasabiAktiv = false;
                        System.out.println("  " + s.getBenutzername() + " spielt " + karte.getName() +
                                " mit Wasabi: " + nigiriPunkte + " Punkte");
                    } else {
                        System.out.println("  " + s.getBenutzername() + " spielt " + karte.getName() +
                                ": " + nigiriPunkte + " Punkte");
                    }
                    punkte += nigiriPunkte;
                }
            }

            if (punkte > 0) {
                s.addPunkte(punkte);
                System.out.println("  " + s.getBenutzername() + " erhaelt insgesamt " + punkte +
                        " Punkte fuer Nigiri");
            }
        }
    }

    /**
     * Berechnet Punkte fuer Teigtaschen (progressiv: 1,3,6,10,15).
     * <p>
     * Fuer mehr als 5 Teigtaschen: 15 + 5 pro zusaetzliche Teigtasche.
     * </p>
     *
     * @param runde Die aktuelle Runde
     * @param spieler Liste der Spieler
     */
    private void berechneTeigtaschenPunkte(Runde runde, List<Spieler> spieler) {
        int[] punkteProStufe = {0, 1, 3, 6, 10, 15};

        for (Spieler s : spieler) {
            List<Karte> karten = runde.getAusgespielteKarten(s);
            long anzahl = karten.stream()
                    .filter(k -> k.getTyp() == KartenTyp.TEIGTASCHE)
                    .count();

            int punkte = 0;
            if (anzahl <= 5) {
                punkte = punkteProStufe[(int) anzahl];
            } else {
                // Fuer mehr als 5 Teigtaschen: 15 + 5 pro zusaetzliche
                punkte = 15 + (int) ((anzahl - 5) * 5);
            }

            if (punkte > 0) {
                s.addPunkte(punkte);
                System.out.println("  " + s.getBenutzername() + " erhaelt " + punkte +
                        " Punkte fuer " + anzahl + " Teigtasche(n)");
            }
        }
    }

    /**
     * Berechnet Punkte fuer Maki (6 Punkte fuer meiste Rollen, 3 fuer zweitmeiste).
     * <p>
     * Bei Gleichstand wird die Punktzahl durch die Anzahl der Spieler geteilt.
     * </p>
     *
     * @param runde Die aktuelle Runde
     * @param spieler Liste der Spieler
     */
    private void berechneMakiPunkte(Runde runde, List<Spieler> spieler) {
        // 1. Maki-Rollen pro Spieler sammeln
        Map<Spieler, Integer> makiRollen = new HashMap<>();

        for (Spieler s : spieler) {
            int rollen = runde.getAusgespielteKarten(s).stream()
                    .filter(k -> k.getTyp() == KartenTyp.MAKI)
                    .mapToInt(k -> {
                        if (k instanceof Maki) {
                            return ((Maki) k).getRollen();
                        }
                        // Fallback: Aus dem Namen extrahieren
                        String name = k.getName();
                        if (name.contains("1 Rolle")) return 1;
                        if (name.contains("2 Rollen")) return 2;
                        if (name.contains("3 Rollen")) return 3;
                        return 0;
                    })
                    .sum();
            makiRollen.put(s, rollen);
        }

        // 2. Spieler nach Rollen sortieren (absteigend)
        List<Map.Entry<Spieler, Integer>> sortiert = makiRollen.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .collect(Collectors.toList());

        if (sortiert.isEmpty()) return;

        int maxRollen = sortiert.get(0).getValue();
        if (maxRollen == 0) {
            System.out.println("  Keine Maki-Rollen gespielt");
            return;
        }

        // 3. Erster Platz (meiste Rollen)
        List<Spieler> erstePlatz = sortiert.stream()
                .filter(e -> e.getValue() == maxRollen)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        int punkteErster = 6 / erstePlatz.size(); // Bei Gleichstand wird geteilt
        for (Spieler s : erstePlatz) {
            s.addPunkte(punkteErster);
            System.out.println("  " + s.getBenutzername() + " erhaelt " + punkteErster +
                    " Punkte fuer Maki (1. Platz mit " + maxRollen + " Rollen)");
        }

        // 4. Zweiter Platz (zweitmeiste Rollen, nur wenn nicht alle gleich sind)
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
                    System.out.println("  " + s.getBenutzername() + " erhaelt " + punkteZweiter +
                            " Punkte fuer Maki (2. Platz mit " + zweiteRollen + " Rollen)");
                }
            }
        }
    }

    /**
     * Berechnet den Pudding-Bonus am Spielende.
     * <p>
     * Regel: Der Spieler mit den meisten Puddings bekommt +6 Punkte,
     * der Spieler mit den wenigsten Puddings bekommt -6 Punkte.
     * </p>
     *
     * @param spieler Liste aller Spieler
     * @param runden Liste aller Runden
     */
    public void berechnePuddingBonus(List<Spieler> spieler, List<Runde> runden) {
        if (spieler == null || runden == null || runden.isEmpty()) {
            System.out.println("Keine Runden fuer Pudding-Bonus vorhanden");
            return;
        }

        System.out.println("\n--- PUDDING-BONUS ---");

        // 1. Pudding-Anzahl pro Spieler sammeln
        Map<Spieler, Integer> puddingAnzahl = new HashMap<>();
        for (Spieler s : spieler) {
            int anzahl = 0;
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

        // 3. Bonus verteilen (wenn ueberhaupt Puddings gespielt wurden)
        if (maxPudding > 0) {
            // +6 Punkte fuer die meisten Puddings
            for (Map.Entry<Spieler, Integer> entry : puddingAnzahl.entrySet()) {
                if (entry.getValue() == maxPudding) {
                    entry.getKey().addPunkte(6);
                    System.out.println("  +6 Punkte fuer " + entry.getKey().getBenutzername() +
                            " (meiste Puddings)");
                }
            }

            // -6 Punkte fuer die wenigsten Puddings (nur wenn nicht alle gleich sind)
            if (maxPudding != minPudding) {
                for (Map.Entry<Spieler, Integer> entry : puddingAnzahl.entrySet()) {
                    if (entry.getValue() == minPudding) {
                        entry.getKey().addPunkte(-6);
                        System.out.println("  -6 Punkte fuer " + entry.getKey().getBenutzername() +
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
     * Zeigt den Punktestand aller Spieler an.
     *
     * @param spieler Liste der Spieler
     */
    private void zeigePunktestand(List<Spieler> spieler) {
        System.out.println("\n--- Punktestand ---");
        for (Spieler s : spieler) {
            System.out.println("  " + s.getBenutzername() + ": " + s.getPunkte() + " Punkte");
        }
    }
}