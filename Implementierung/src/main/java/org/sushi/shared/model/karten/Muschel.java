package org.sushi.shared.model.karten;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

/**
 * Muschel-Karte
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class Muschel extends Karte {

    public Muschel() {
        super(KartenTyp.MUSCHEL, "Muschel", 0);
    }

    @Override
    public int berechnePunkte(Spieler spieler) {
        // TODO: Muschel-Regeln implementieren
        return 0;
    }
}