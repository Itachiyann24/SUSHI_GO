package org.sushi.shared.model.karten;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

/**
 * Sashimi-Karte - 10 Punkte für 3 Karten
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class Sashimi extends Karte {

    public Sashimi() {
        super(KartenTyp.SASHIMI, "Sashimi", 0);
    }

    @Override
    public int berechnePunkte(Spieler spieler) {
        return 0;
    }
}