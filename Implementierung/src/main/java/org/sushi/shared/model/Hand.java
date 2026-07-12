package org.sushi.shared.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Repraesentiert die Hand eines Spielers.
 * <p>
 * Die Hand enthaelt die Karten, die ein Spieler aktuell auf der Hand hat.
 * Sie bietet Methoden zum Hinzufuegen, Entfernen und Abfragen von Karten.
 * </p>
 * <p>
 * Eine Hand kann leer sein und wird zu Beginn einer Runde mit Karten
 * befuellt. Waehrend des Spiels werden Karten aus der Hand entfernt,
 * wenn sie ausgespielt werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 11.0
 * @see Karte
 * @see Spieler
 */
public class Hand {

    private final List<Karte> karten;

    /**
     * Standardkonstruktor fuer eine leere Hand.
     */
    public Hand() {
        this.karten = new ArrayList<>();
    }

    /**
     * Konstruktor fuer eine Hand mit vorgegebenen Karten.
     *
     * @param karten Die initiale Liste der Karten
     */
    public Hand(List<Karte> karten) {
        this.karten = new ArrayList<>();
        if (karten != null) {
            this.karten.addAll(karten);
        }
    }

    /**
     * Fuegt eine Karte zur Hand hinzu.
     *
     * @param karte Die hinzuzufuegende Karte
     * @throws IllegalArgumentException wenn die Karte null ist
     */
    public void karteHinzufuegen(Karte karte) {
        if (karte == null) {
            throw new IllegalArgumentException("Karte darf nicht null sein!");
        }
        karten.add(karte);
    }

    /**
     * Fuegt mehrere Karten zur Hand hinzu.
     *
     * @param neueKarten Die Liste der hinzuzufuegenden Karten
     */
    public void kartenHinzufuegen(List<Karte> neueKarten) {
        if (neueKarten != null) {
            karten.addAll(neueKarten);
        }
    }

    /**
     * Entfernt eine Karte aus der Hand.
     *
     * @param karte Die zu entfernende Karte
     * @return true, wenn die Karte erfolgreich entfernt wurde
     * @throws IllegalArgumentException wenn die Karte null ist
     */
    public boolean karteEntfernen(Karte karte) {
        if (karte == null) {
            throw new IllegalArgumentException("Karte darf nicht null sein!");
        }
        return karten.remove(karte);
    }

    /**
     * Entfernt eine Karte anhand ihres Namens aus der Hand.
     *
     * @param kartenName Der Name der zu entfernenden Karte
     * @return Die entfernte Karte oder null, falls keine Karte mit diesem Namen gefunden wurde
     */
    public Karte karteEntfernen(String kartenName) {
        if (kartenName == null || kartenName.isEmpty()) {
            return null;
        }
        for (int i = 0; i < karten.size(); i++) {
            Karte k = karten.get(i);
            if (k != null && k.getName() != null && k.getName().equals(kartenName)) {
                return karten.remove(i);
            }
        }
        return null;
    }

    /**
     * Prueft, ob eine Karte mit einem bestimmten Namen in der Hand ist.
     *
     * @param kartenName Der Name der gesuchten Karte
     * @return true, wenn die Karte in der Hand ist
     */
    public boolean enthaeltKarte(String kartenName) {
        if (kartenName == null || kartenName.isEmpty()) {
            return false;
        }
        for (Karte k : karten) {
            if (k != null && k.getName() != null && k.getName().equals(kartenName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Prueft, ob eine bestimmte Karte in der Hand ist.
     *
     * @param karte Die gesuchte Karte
     * @return true, wenn die Karte in der Hand ist
     */
    public boolean enthaeltKarte(Karte karte) {
        if (karte == null) {
            return false;
        }
        return karten.contains(karte);
    }

    /**
     * Gibt eine Kopie der Kartenliste zurueck.
     *
     * @return Eine neue Liste mit allen Karten der Hand
     */
    public List<Karte> getKarten() {
        return new ArrayList<>(karten);
    }

    /**
     * Gibt die Anzahl der Karten in der Hand zurueck.
     *
     * @return Die Anzahl der Karten
     */
    public int getAnzahlKarten() {
        return karten.size();
    }

    /**
     * Prueft, ob die Hand leer ist.
     *
     * @return true, wenn keine Karten in der Hand sind
     */
    public boolean isEmpty() {
        return karten.isEmpty();
    }

    /**
     * Leert die Hand.
     * <p>
     * Entfernt alle Karten aus der Hand.
     * </p>
     */
    public void clear() {
        karten.clear();
    }

    /**
     * Gibt eine String-Repraesentation der Hand zurueck.
     *
     * @return Die String-Repraesentation der Hand
     */
    @Override
    public String toString() {
        return "Hand{" +
                "anzahlKarten=" + karten.size() +
                ", karten=" + karten +
                '}';
    }
}