package org.sushi.shared.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Repräsentiert die Hand eines Spielers mit Karten
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class Hand {

    private List<Karte> karten;

    /**
     * Erstellt eine leere Hand
     */
    public Hand() {
        this.karten = new ArrayList<>();
    }

    /**
     * Erstellt eine Hand mit vorgegebenen Karten
     *
     * @param karten Die Karten für die Hand
     */
    public Hand(List<Karte> karten) {
        this.karten = new ArrayList<>(karten);
    }

    /**
     * Fügt eine Karte zur Hand hinzu
     *
     * @param karte Die hinzuzufügende Karte (darf nicht null sein)
     * @throws IllegalArgumentException wenn die Karte null ist
     */
    public void karteHinzufuegen(Karte karte) {
        if (karte == null) {
            throw new IllegalArgumentException("Karte darf nicht null sein");
        }
        karten.add(karte);
    }

    /**
     * Entfernt eine bestimmte Karte aus der Hand
     *
     * @param karte Die zu entfernende Karte
     * @throws IllegalArgumentException wenn die Karte nicht in der Hand ist
     */
    public void karteEntfernen(Karte karte) {
        if (!karten.remove(karte)) {
            throw new IllegalArgumentException("Karte nicht in der Hand");
        }
    }

    /**
     * Entfernt eine Karte an einem bestimmten Index
     *
     * @param index Der Index der zu entfernenden Karte
     * @return Die entfernte Karte
     * @throws IllegalArgumentException wenn der Index ungültig ist
     */
    public Karte karteEntfernen(int index) {
        if (index < 0 || index >= karten.size()) {
            throw new IllegalArgumentException("Ungültiger Index: " + index);
        }
        return karten.remove(index);
    }

    /**
     * Gibt eine Kopie aller Karten in der Hand zurück
     *
     * @return Liste aller Karten
     */
    public List<Karte> getKarten() {
        return new ArrayList<>(karten);
    }

    /**
     * Gibt die Anzahl der Karten in der Hand zurück
     *
     * @return Anzahl der Karten
     */
    public int getAnzahlKarten() {
        return karten.size();
    }

    /**
     * Prüft, ob die Hand leer ist
     *
     * @return true wenn keine Karten vorhanden, sonst false
     */
    public boolean isEmpty() {
        return karten.isEmpty();
    }

    /**
     * Leert die Hand (entfernt alle Karten)
     */
    public void clear() {
        karten.clear();
    }

    @Override
    public String toString() {
        return "Hand mit " + karten.size() + " Karten: " + karten;
    }
}