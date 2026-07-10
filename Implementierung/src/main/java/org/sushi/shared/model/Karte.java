package org.sushi.shared.model;

import org.sushi.shared.enums.KartenTyp;

/**
 * Abstrakte Basisklasse für alle Karten im Spiel Sushi Go!
 *
 * @author SEP Gruppe 06
 * @version 11.0
 */
public abstract class Karte {

    protected final KartenTyp typ;
    protected final String name;
    protected int wert;

    public Karte(KartenTyp typ, String name) {
        this.typ = typ;
        this.name = name;
        this.wert = 0;
    }

    public Karte(KartenTyp typ, String name, int wert) {
        this.typ = typ;
        this.name = name;
        this.wert = wert;
    }

    public KartenTyp getTyp() {
        return typ;
    }

    public String getName() {
        return name;
    }

    public int getWert() {
        return wert;
    }

    public abstract int berechnePunkte(Spieler spieler);

    @Override
    public String toString() {
        return name;
    }
}