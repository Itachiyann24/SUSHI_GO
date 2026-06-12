package org.sushi.shared.model.karten;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

/**
 * Stäbchen-Karte - Erlaubt, in einem späteren Zug zwei Karten zu spielen
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class Staebchen extends Karte {

    public Staebchen() {
        super(KartenTyp.STAEBCHE, "Stäbchen", 0);
    }

    @Override
    public int berechnePunkte(Spieler spieler) {
        return 0;
    }
}