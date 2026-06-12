package org.sushi.shared.model.karten;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

/**
 * Tempura-Karte - 5 Punkte für 2 Karten
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class Tempura extends Karte {

    public Tempura() {
        super(KartenTyp.TEMPURA, "Tempura", 0);
    }

    @Override
    public int berechnePunkte(Spieler spieler) {
        // Punkte werden später paarweise berechnet
        return 0;
    }
}