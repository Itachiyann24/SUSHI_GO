package org.sushi.shared.model.karten;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

/**
 * Teigtasche-Karte - progressive Punktzahl (1,3,6,10,15)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class Teigtasche extends Karte {

    public Teigtasche() {
        super(KartenTyp.TEIGTASCHE, "Teigtasche", 0);
    }

    @Override
    public int berechnePunkte(Spieler spieler) {
        return 0;
    }
}