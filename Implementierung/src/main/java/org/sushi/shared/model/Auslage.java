package org.sushi.shared.model;

import java.util.List;

/**
 * Repraesentiert die Auslage eines Spielers in einer Runde.
 * <p>
 * Die Auslage enthaelt die Karten, die ein Spieler in der aktuellen
 * Runde ausgespielt hat. Diese Karten werden nach dem Ende der Runde
 * zur Punkteberechnung herangezogen.
 * </p>
 * <p>
 * Typische Verwendungszwecke sind:
 * <ul>
 *   <li>Speicherung der ausgespielten Karten eines Spielers</li>
 *   <li>Berechnung der Punkte am Ende einer Runde</li>
 *   <li>Anzeige der Karten in der REVEAL-Phase</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see Karte
 * @see Spieler
 * @see org.sushi.server.logic.PunkteBerechnung
 */
public class Auslage {

    private List<Karte> karten;

    /**
     * Standardkonstruktor fuer die Auslage.
     * <p>
     * Erstellt eine leere Auslage ohne Karten.
     * </p>
     */
    public Auslage() {
        // Standardkonstruktor
    }

    /**
     * Konstruktor fuer die Auslage mit einer vorgegebenen Kartenliste.
     *
     * @param karten Die initiale Liste der Karten in der Auslage
     */
    public Auslage(List<Karte> karten) {
        this.karten = karten;
    }

    /**
     * Gibt die Karten in der Auslage zurueck.
     *
     * @return Die Liste der Karten
     */
    public List<Karte> getKarten() {
        return karten;
    }

    /**
     * Setzt die Karten in der Auslage.
     *
     * @param karten Die neue Liste der Karten
     */
    public void setKarten(List<Karte> karten) {
        this.karten = karten;
    }

    /**
     * Fuegt eine Karte zur Auslage hinzu.
     *
     * @param karte Die hinzuzufuegende Karte
     */
    public void addKarte(Karte karte) {
        karten.add(karte);
    }

    /**
     * Entfernt eine Karte aus der Auslage.
     *
     * @param karte Die zu entfernende Karte
     * @return true, wenn die Karte erfolgreich entfernt wurde
     */
    public boolean removeKarte(Karte karte) {
        return karten.remove(karte);
    }

    /**
     * Gibt die Anzahl der Karten in der Auslage zurueck.
     *
     * @return Die Anzahl der Karten
     */
    public int getAnzahlKarten() {
        return karten != null ? karten.size() : 0;
    }

    /**
     * Prueft, ob die Auslage leer ist.
     *
     * @return true, wenn keine Karten in der Auslage sind
     */
    public boolean isEmpty() {
        return karten == null || karten.isEmpty();
    }

    /**
     * Leert die Auslage.
     * <p>
     * Entfernt alle Karten aus der Auslage.
     * </p>
     */
    public void clear() {
        if (karten != null) {
            karten.clear();
        }
    }

    /**
     * Gibt eine String-Repraesentation der Auslage zurueck.
     *
     * @return Die Anzahl der Karten als String
     */
    @Override
    public String toString() {
        return "Auslage{" +
                "kartenAnzahl=" + getAnzahlKarten() +
                '}';
    }
}