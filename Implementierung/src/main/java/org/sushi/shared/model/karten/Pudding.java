package org.sushi.shared.model.karten;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

/**
 * Pudding-Karte - Wird am Ende des Spiels gewertet
 * +6 Punkte für die meisten, -6 Punkte für die wenigsten
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class Pudding extends Karte {

    public Pudding() {
        super(KartenTyp.PUDDING, "Pudding", 0);
    }

    @Override
    public int berechnePunkte(Spieler spieler) {
        return 0;
    }
}