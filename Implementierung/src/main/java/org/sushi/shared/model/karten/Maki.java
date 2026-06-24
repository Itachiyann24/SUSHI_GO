package org.sushi.shared.model.karten;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

/**
 * Maki-Karte - Repräsentiert eine Maki-Karte im Spiel Sushi Go!
 *
 * Die Maki-Karte hat eine bestimmte Anzahl von Rollen (1, 2 oder 3).
 * Die Punkte werden erst am Ende einer Runde berechnet, basierend auf
 * der Gesamtanzahl der Maki-Rollen aller Spieler.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 *
 * @see Karte
 * @see KartenTyp#MAKI
 */
public class Maki extends Karte {

    /** Anzahl der Maki-Rollen auf dieser Karte (1, 2 oder 3) */
    private final int rollen;

    /**
     * Konstruktor für eine Maki-Karte.
     *
     * @param rollen Die Anzahl der Maki-Rollen (1, 2 oder 3)
     *
     * @throws IllegalArgumentException wenn rollen kleiner als 1 oder größer als 3 ist
     */
    public Maki(int rollen) {
        super(KartenTyp.MAKI, "Maki (" + rollen + " Rollen)", 0);

        // Validierung der Rollen-Anzahl (gemäß Sushi Go! Regeln)
        if (rollen < 1 || rollen > 3) {
            throw new IllegalArgumentException("Ungültige Anzahl von Maki-Rollen: " + rollen +
                    ". Erlaubt sind 1, 2 oder 3.");
        }

        this.rollen = rollen;
    }

    /**
     * Gibt die Anzahl der Maki-Rollen zurück.
     *
     * @return Die Anzahl der Rollen auf dieser Karte (1, 2 oder 3)
     */
    public int getRollen() {
        return rollen;
    }

    /**
     * Berechnet die Punkte für diese Maki-Karte.
     *
     * Die Punkte für Maki werden nicht einzeln berechnet, sondern
     * erst in der Rundenwertung ({@link org.sushi.shared.model.Runde})
     * basierend auf allen Maki-Karten aller Spieler.
     *
     * @param spieler Der Spieler, der diese Karte besitzt (wird nicht verwendet)
     * @return 0 (Punkte werden später in der Rundenwertung berechnet)
     *
     * @see org.sushi.shared.model.Runde#werteRundeAus()
     */
    @Override
    public int berechnePunkte(Spieler spieler) {
        // Punkte werden später in der Rundenwertung berechnet
        return 0;
    }

    /**
     * Gibt eine String-Repräsentation der Maki-Karte zurück.
     *
     * @return Ein String mit dem Namen und der Anzahl der Rollen
     */
    @Override
    public String toString() {
        return "Maki (" + rollen + " Rollen)";
    }
}