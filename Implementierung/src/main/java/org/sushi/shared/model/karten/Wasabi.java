package org.sushi.shared.model.karten;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

/**
 * Wasabi-Karte - Verdreifacht den nächsten Nigiri
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class Wasabi extends Karte {

    public Wasabi() {
        super(KartenTyp.WASABI, "Wasabi", 0);
    }

    @Override
    public int berechnePunkte(Spieler spieler) {
        return 0;
    }
}