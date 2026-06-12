package org.sushi.shared.model.karten;

import org.sushi.shared.enums.KartenTyp;
import org.sushi.shared.model.Karte;
import org.sushi.shared.model.Spieler;

/**
 * Nigiri-Karte - Punkte: Lachs=2, Thunfisch=3, Ei=1
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class Nigiri extends Karte {

    private final NigiriTyp nigiriTyp;

    public Nigiri(NigiriTyp nigiriTyp) {
        super(KartenTyp.NIGIRI, "Nigiri (" + nigiriTyp.name() + ")", nigiriTyp.getPunkte());
        this.nigiriTyp = nigiriTyp;
    }

    public NigiriTyp getNigiriTyp() {
        return nigiriTyp;
    }

    @Override
    public int berechnePunkte(Spieler spieler) {
        return wert;
    }
}