package org.sushi.shared.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Repraesentiert einen einzelnen Zug im Sushi Go!-Spiel.
 * <p>
 * Ein Zug besteht aus der Kartenauswahl aller Spieler in einer Runde.
 * Jeder Spieler waehlt eine Karte aus seiner Hand, die dann fuer diesen
 * Zug gespeichert wird. Nachdem alle Spieler gewaehlt haben, werden die
 * Karten aufgedeckt (REVEAL) und die naechste Runde beginnt.
 * </p>
 * <p>
 * Ein Zug enthaelt:
 * <ul>
 *   <li>Die Nummer des Zugs</li>
 *   <li>Die gewaehlten Karten aller Spieler (Spieler-ID -> Kartenname)</li>
 *   <li>Den Status des Zugs (offen/abgeschlossen)</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see Runde
 * @see Spieler
 * @see Karte
 */
public class Zug {

    private final int zugNummer;
    private final Map<String, String> gewaehlteKarten;
    private boolean abgeschlossen;

    /**
     * Konstruktor fuer einen neuen Zug.
     *
     * @param zugNummer Die Nummer des Zugs
     */
    public Zug(int zugNummer) {
        this.zugNummer = zugNummer;
        this.gewaehlteKarten = new HashMap<>();
        this.abgeschlossen = false;
    }

    /**
     * Gibt die Nummer des Zugs zurueck.
     *
     * @return Die Zug-Nummer
     */
    public int getZugNummer() {
        return zugNummer;
    }

    /**
     * Registriert die Kartenwahl eines Spielers fuer diesen Zug.
     *
     * @param spielerId Die ID des Spielers
     * @param kartenName Der Name der gewaehlten Karte
     * @return true, wenn die Wahl erfolgreich registriert wurde
     */
    public boolean karteWaehlen(String spielerId, String kartenName) {
        if (abgeschlossen) {
            System.err.println("Zug " + zugNummer + " ist bereits abgeschlossen!");
            return false;
        }
        if (gewaehlteKarten.containsKey(spielerId)) {
            System.err.println("Spieler " + spielerId + " hat bereits gewaehlt!");
            return false;
        }
        gewaehlteKarten.put(spielerId, kartenName);
        return true;
    }

    /**
     * Prueft, ob ein Spieler bereits gewaehlt hat.
     *
     * @param spielerId Die ID des Spielers
     * @return true, wenn der Spieler bereits gewaehlt hat
     */
    public boolean spielerHatGewaehlt(String spielerId) {
        return gewaehlteKarten.containsKey(spielerId);
    }

    /**
     * Gibt die gewaehlte Karte eines Spielers zurueck.
     *
     * @param spielerId Die ID des Spielers
     * @return Der Name der gewaehlten Karte oder null
     */
    public String getKarteFuerSpieler(String spielerId) {
        return gewaehlteKarten.get(spielerId);
    }

    /**
     * Gibt alle gewaehlten Karten zurueck.
     *
     * @return Map mit Spieler-ID und Kartenname
     */
    public Map<String, String> getGewaehlteKarten() {
        return new HashMap<>(gewaehlteKarten);
    }

    /**
     * Gibt die Anzahl der Spieler zurueck, die gewaehlt haben.
     *
     * @return Die Anzahl der Wahlen
     */
    public int getAnzahlWahlen() {
        return gewaehlteKarten.size();
    }

    /**
     * Prueft, ob der Zug abgeschlossen ist.
     *
     * @return true, wenn der Zug abgeschlossen ist
     */
    public boolean isAbgeschlossen() {
        return abgeschlossen;
    }

    /**
     * Schliesst den Zug ab.
     * <p>
     * Nach dem Abschluss koennen keine weiteren Karten mehr gewaehlt werden.
     * </p>
     */
    public void abschliessen() {
        this.abgeschlossen = true;
    }

    /**
     * Prueft, ob alle Spieler gewaehlt haben.
     *
     * @param spielerAnzahl Die Gesamtanzahl der Spieler
     * @return true, wenn alle Spieler gewaehlt haben
     */
    public boolean alleSpielerHabenGewaehlt(int spielerAnzahl) {
        return gewaehlteKarten.size() >= spielerAnzahl;
    }

    /**
     * Gibt eine String-Repraesentation des Zugs zurueck.
     *
     * @return Die String-Repraesentation
     */
    @Override
    public String toString() {
        return "Zug{" +
                "zugNummer=" + zugNummer +
                ", wahlen=" + gewaehlteKarten.size() +
                ", abgeschlossen=" + abgeschlossen +
                '}';
    }
}