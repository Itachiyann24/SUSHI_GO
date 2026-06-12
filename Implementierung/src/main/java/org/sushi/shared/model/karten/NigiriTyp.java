package org.sushi.shared.model.karten;

/**
 * Nigiri-Typen mit ihren Punktwerten
 */
public enum NigiriTyp {
    LACHS(2),
    THUNFISCH(3),
    EI(1);

    private final int punkte;

    NigiriTyp(int punkte) {
        this.punkte = punkte;
    }

    public int getPunkte() {
        return punkte;
    }
}
