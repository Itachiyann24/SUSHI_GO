package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;

/**
 * Abstrakte Basisklasse fuer alle Karten im Spiel Sushi Go!
 * <p>
 * Diese Klasse definiert die grundlegenden Eigenschaften und Methoden,
 * die alle Karten im Spiel gemeinsam haben. Jede konkrete Kartenart
 * (z.B. Maki, Sashimi, Tempura) erbt von dieser Klasse und implementiert
 * die spezifische Punkteberechnung.
 * </p>
 * <p>
 * Eigenschaften einer Karte:
 * <ul>
 *   <li>Typ ({@link KartenTyp}) - bestimmt die Kategorie der Karte</li>
 *   <li>Name - der anzeigbare Name der Karte</li>
 *   <li>Wert - der grundlegende Punktwert (kann je nach Kontext variieren)</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 11.0
 * @see KartenTyp
 * @see Spieler
 * @see org.sushi.server.logic.PunkteBerechnung
 */
public abstract class Karte {

    protected final KartenTyp typ;
    protected final String name;
    protected int wert;

    /**
     * Konstruktor fuer eine Karte ohne initialen Wert.
     *
     * @param typ Der Kartentyp
     * @param name Der Name der Karte
     */
    public Karte(KartenTyp typ, String name) {
        this.typ = typ;
        this.name = name;
        this.wert = 0;
    }

    /**
     * Konstruktor fuer eine Karte mit initialem Wert.
     *
     * @param typ Der Kartentyp
     * @param name Der Name der Karte
     * @param wert Der initiale Wert der Karte
     */
    public Karte(KartenTyp typ, String name, int wert) {
        this.typ = typ;
        this.name = name;
        this.wert = wert;
    }

    /**
     * Gibt den Kartentyp zurueck.
     *
     * @return Der Kartentyp
     */
    public KartenTyp getTyp() {
        return typ;
    }

    /**
     * Gibt den Namen der Karte zurueck.
     *
     * @return Der Name der Karte
     */
    public String getName() {
        return name;
    }

    /**
     * Gibt den Wert der Karte zurueck.
     *
     * @return Der Kartenwert
     */
    public int getWert() {
        return wert;
    }

    /**
     * Berechnet die Punkte fuer diese Karte im Kontext eines Spielers.
     * <p>
     * Diese Methode muss von jeder konkreten Kartenklasse implementiert
     * werden, da die Punkteberechnung je nach Kartentyp unterschiedlich ist.
     * </p>
     *
     * @param spieler Der Spieler, der die Karte gespielt hat
     * @return Die berechneten Punkte
     */
    public abstract int berechnePunkte(Spieler spieler);

    /**
     * Gibt eine String-Repraesentation der Karte zurueck.
     *
     * @return Der Name der Karte
     */
    @Override
    public String toString() {
        return name;
    }
}