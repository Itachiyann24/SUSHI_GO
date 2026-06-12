package org.sushi.shared.model.karten;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

/**
 * Maki-Karte - Anzahl der Maki-Rollen wird über alle Runden gesammelt
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class Maki extends Karte {

    private final int rollen;

    public Maki(int rollen) {
        super(KartenTyp.MAKI, "Maki (" + rollen + ")", 0);
        this.rollen = rollen;
    }

    public int getRollen() {
        return rollen;
    }

    @Override
    public int berechnePunkte(Spieler spieler) {
        // Punkte werden später in der Rundenwertung berechnet
        return 0;
    }
}