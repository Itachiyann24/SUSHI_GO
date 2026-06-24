package org.sushi.shared.model;

import org.sushi.shared.model.Spieler;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Verwaltet eine Spielsession fuer einen Raum.
 * Speichert die gewaehlten Karten der Spieler pro Zug.
 * Alle Spieler waehlen simultan - es gibt keine Zugreihenfolge.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class SpielSession {

    /** Die ID des Raums */
    private final String raumId;

    /** Der Name des Raums */
    private final String raumName;

    /** Map von Spieler-ID zu Spieler-Objekt (LinkedHashMap behaelt Einfuegereihenfolge) */
    private final Map<String, Spieler> spieler;

    /** Liste der Spieler-IDs in Beitrittsreihenfolge */
    private final List<String> spielerReihenfolge;

    /** Gewaehlte Karten pro Zug: Map von Zugnummer zu (Spieler-ID -> Kartenname) */
    private final Map<Integer, Map<String, String>> gewaehlteKarten;

    /** Karten fuer die Enthuellung nachdem alle gewaehlt haben */
    private Map<String, String> kartenFuerEnthuellung;

    /** Aktuelle Runde (1, 2 oder 3) */
    private int aktuelleRunde;

    /** Aktueller Zug innerhalb der Runde */
    private int aktuellerZug;

    /** Maximale Anzahl der Zuege pro Runde (abhängig von Spieleranzahl) */
    private int maxZuegeProRunde;

    /** Aktueller Spielstatus (WAITING, CARD_SELECTION, REVEAL, ROUND_END, GAME_END) */
    private String spielStatus;

    /**
     * Konstruktor fuer eine neue Spielsession.
     *
     * @param raumId   Die ID des Raums
     * @param raumName Der Name des Raums
     */
    public SpielSession(String raumId, String raumName) {
        this.raumId = raumId;
        this.raumName = raumName;
        this.spieler = new LinkedHashMap<>();  // Behaelt Einfuegereihenfolge
        this.spielerReihenfolge = new ArrayList<>();
        this.gewaehlteKarten = new ConcurrentHashMap<>();
        this.kartenFuerEnthuellung = new HashMap<>();
        this.aktuelleRunde = 1;
        this.aktuellerZug = 1;
        this.maxZuegeProRunde = 0;
        this.spielStatus = "WAITING";
    }

    // ============================================================
    // 1. VERWALTUNG DER SPIELER
    // ============================================================

    /**
     * Fuegt einen Spieler zur Session hinzu.
     * Die Reihenfolge des Hinzufuegens wird fuer die Anzeige gespeichert.
     *
     * @param spieler Der hinzuzufuegende Spieler
     */
    public void addSpieler(Spieler spieler) {
        this.spieler.put(spieler.getId(), spieler);
        this.spielerReihenfolge.add(spieler.getId());
        System.out.println("Spieler " + spieler.getBenutzername() + " zur Session hinzugefuegt");
    }

    /**
     * Entfernt einen Spieler aus der Session.
     *
     * @param spielerId Die ID des zu entfernenden Spielers
     */
    public void removeSpieler(String spielerId) {
        Spieler entfernt = this.spieler.remove(spielerId);
        if (entfernt != null) {
            this.spielerReihenfolge.remove(spielerId);
            System.out.println("Spieler " + entfernt.getBenutzername() + " aus Session entfernt");
        }
    }

    /**
     * Gibt die Spieler in der Reihenfolge zurueck, in der sie der Session beigetreten sind.
     * Wird fuer die Anzeige der Spielerreihenfolge im Warteraum verwendet.
     *
     * @return Liste der Spieler in Beitrittsreihenfolge
     */
    public List<Spieler> getSpielerInReihenfolge() {
        List<Spieler> result = new ArrayList<>();
        for (String id : spielerReihenfolge) {
            Spieler s = spieler.get(id);
            if (s != null) {
                result.add(s);
            }
        }
        return result;
    }

    /**
     * Gibt alle Spieler als Map zurueck.
     *
     * @return Map von Spieler-ID zu Spieler
     */
    public Map<String, Spieler> getSpieler() {
        return new HashMap<>(spieler);
    }

    /**
     * Gibt die Anzahl der Spieler zurueck.
     *
     * @return Anzahl der Spieler
     */
    public int getSpielerAnzahl() {
        return spieler.size();
    }

    /**
     * Gibt die IDs aller Spieler zurueck.
     *
     * @return Liste der Spieler-IDs
     */
    public List<String> getSpielerIds() {
        return new ArrayList<>(spieler.keySet());
    }

    // ============================================================
    // 2. KARTENAUSWAHL (SIMULTAN)
    // ============================================================

    /**
     * Speichert die gewaehlte Karte eines Spielers fuer einen bestimmten Zug.
     *
     * @param spielerId  Die ID des Spielers
     * @param kartenName Der Name der gewaehlten Karte
     * @param zug        Die Zugnummer
     * @return true, wenn die Wahl erfolgreich gespeichert wurde
     */
    public boolean karteWaehlen(String spielerId, String kartenName, int zug) {
        if (!spieler.containsKey(spielerId)) {
            System.err.println("Spieler " + spielerId + " nicht in der Session");
            return false;
        }

        if (spielerHatGewaehlt(spielerId, zug)) {
            System.err.println("Spieler " + spielerId + " hat bereits gewaehlt");
            return false;
        }

        if (!gewaehlteKarten.containsKey(zug)) {
            gewaehlteKarten.put(zug, new ConcurrentHashMap<>());
        }

        gewaehlteKarten.get(zug).put(spielerId, kartenName);
        System.out.println("Spieler " + spielerId + " waehlt Karte: " + kartenName + " (Zug " + zug + ")");

        return true;
    }

    /**
     * Prueft, ob ein bestimmter Spieler fuer einen Zug bereits gewaehlt hat.
     *
     * @param spielerId Die ID des Spielers
     * @param zug       Die Zugnummer
     * @return true, wenn der Spieler bereits gewaehlt hat
     */
    public boolean spielerHatGewaehlt(String spielerId, int zug) {
        if (!gewaehlteKarten.containsKey(zug)) {
            return false;
        }
        return gewaehlteKarten.get(zug).containsKey(spielerId);
    }

    /**
     * Prueft, ob alle Spieler ihre Karte fuer einen Zug gewaehlt haben.
     *
     * @param zug Die Zugnummer
     * @return true, wenn alle Spieler gewaehlt haben
     */
    public boolean alleSpielerHabenGewaehlt(int zug) {
        if (!gewaehlteKarten.containsKey(zug)) {
            return false;
        }
        return gewaehlteKarten.get(zug).size() >= spieler.size();
    }

    /**
     * Gibt die Anzahl der Spieler zurueck, die fuer einen Zug gewaehlt haben.
     *
     * @param zug Die Zugnummer
     * @return Anzahl der Spieler, die gewaehlt haben
     */
    public int getAnzahlGewaehlt(int zug) {
        if (!gewaehlteKarten.containsKey(zug)) {
            return 0;
        }
        return gewaehlteKarten.get(zug).size();
    }

    /**
     * Gibt die Spieler zurueck, die noch nicht gewaehlt haben.
     *
     * @param zug Die Zugnummer
     * @return Liste der Spieler-IDs, die noch nicht gewaehlt haben
     */
    public List<String> getSpielerOhneWahl(int zug) {
        List<String> result = new ArrayList<>();
        Map<String, String> wahlen = gewaehlteKarten.getOrDefault(zug, new HashMap<>());
        for (String spielerId : spieler.keySet()) {
            if (!wahlen.containsKey(spielerId)) {
                result.add(spielerId);
            }
        }
        return result;
    }

    /**
     * Gibt die gewaehlten Karten fuer einen bestimmten Zug zurueck.
     *
     * @param zug Die Zugnummer
     * @return Map von Spieler-ID zu Kartenname
     */
    public Map<String, String> getKartenFuerZug(int zug) {
        return gewaehlteKarten.getOrDefault(zug, new HashMap<>());
    }

    /**
     * Gibt die gewaehlten Karten fuer den aktuellen Zug zurueck (mit Spielernamen).
     *
     * @return Map von Spielername zu Kartenname
     */
    public Map<String, String> getAktuelleKartenMitNamen() {
        Map<String, String> result = new HashMap<>();
        Map<String, String> karten = gewaehlteKarten.get(aktuellerZug);

        if (karten != null) {
            for (Map.Entry<String, String> entry : karten.entrySet()) {
                Spieler spieler = this.spieler.get(entry.getKey());
                if (spieler != null) {
                    result.put(spieler.getBenutzername(), entry.getValue());
                }
            }
        }
        return result;
    }

    /**
     * Setzt die Auswahl fuer den aktuellen Zug zurueck.
     */
    public void resetChoicesForCurrentTurn() {
        gewaehlteKarten.put(aktuellerZug, new ConcurrentHashMap<>());
        System.out.println("Auswahl fuer Zug " + aktuellerZug + " zurueckgesetzt");
    }

    /**
     * Loescht alle Wahlen fuer einen bestimmten Zug.
     *
     * @param zug Die Zugnummer
     */
    public void clearChoicesForTurn(int zug) {
        gewaehlteKarten.remove(zug);
        System.out.println("Wahlen fuer Zug " + zug + " geloescht");
    }

    // ============================================================
    // 3. ENTHUELLUNG
    // ============================================================

    public void setGewaehlteKartenFuerEnthuellung(Map<String, String> karten) {
        this.kartenFuerEnthuellung = new HashMap<>(karten);
        System.out.println("Karten fuer Enthuellung gespeichert: " + karten.size() + " Karten");
    }

    public Map<String, String> getGewaehlteKartenFuerEnthuellung() {
        return kartenFuerEnthuellung != null ? new HashMap<>(kartenFuerEnthuellung) : Map.of();
    }

    public void clearEnthuellung() {
        kartenFuerEnthuellung = new HashMap<>();
        System.out.println("Enthuellung geloescht");
    }

    // ============================================================
    // 4. STEUERUNG DER RUNDEN UND ZUEGE
    // ============================================================

    public void naechsterZug() {
        aktuellerZug++;
        System.out.println("Naechster Zug: " + aktuellerZug);
    }

    public void naechsteRunde() {
        aktuelleRunde++;
        aktuellerZug = 1;
        gewaehlteKarten.clear();
        kartenFuerEnthuellung = new HashMap<>();
        System.out.println("Naechste Runde: " + aktuelleRunde);
    }

    public void reset() {
        aktuelleRunde = 1;
        aktuellerZug = 1;
        gewaehlteKarten.clear();
        kartenFuerEnthuellung = new HashMap<>();
        System.out.println("Session wurde zurueckgesetzt");
    }

    public boolean istRundeBeendet() {
        return aktuellerZug > maxZuegeProRunde;
    }

    public int getVerbleibendeZuege() {
        return Math.max(0, maxZuegeProRunde - aktuellerZug + 1);
    }

    // ============================================================
    // 5. GETTER UND SETTER
    // ============================================================

    public String getRaumId() {
        return raumId;
    }

    public String getRaumName() {
        return raumName;
    }

    public int getAktuelleRunde() {
        return aktuelleRunde;
    }

    public void setAktuelleRunde(int aktuelleRunde) {
        this.aktuelleRunde = aktuelleRunde;
    }

    public int getAktuellerZug() {
        return aktuellerZug;
    }

    public void setAktuellerZug(int aktuellerZug) {
        this.aktuellerZug = aktuellerZug;
    }

    public int getMaxZuegeProRunde() {
        return maxZuegeProRunde;
    }

    public void setMaxZuegeProRunde(int maxZuegeProRunde) {
        this.maxZuegeProRunde = maxZuegeProRunde;
        System.out.println("Maximale Zuege pro Runde: " + maxZuegeProRunde);
    }

    public String getSpielStatus() {
        return spielStatus;
    }

    public void setSpielStatus(String spielStatus) {
        this.spielStatus = spielStatus;
        System.out.println("Spielstatus: " + spielStatus);
    }

    public boolean isEmpty() {
        return spieler.isEmpty();
    }
}