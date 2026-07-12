package org.sushi.shared.enums;

/**
 * Status eines laufenden Spiels.
 * <p>
 * Diese Enumeration definiert die moeglichen Status eines Spiels
 * im Sushi Go!-System. Sie wird verwendet, um den aktuellen Zustand
 * eines Spiels zu verfolgen.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.shared.model.Spiel
 * @see org.sushi.shared.model.SpielSession
 * @see org.sushi.server.service.SpielService
 */
public enum SpielStatus {

    /**
     * Das Spiel laeuft aktiv.
     * <p>
     * Das Spiel befindet sich in einer aktiven Phase, in der
     * Spieler Karten auswaehlen und das Spiel fortgesetzt wird.
     * </p>
     */
    LAEUFT,

    /**
     * Das Spiel ist beendet.
     * <p>
     * Das Spiel wurde abgeschlossen. Der Gewinner wurde ermittelt
     * und es koennen keine weiteren Aktionen mehr durchgefuehrt werden.
     * </p>
     */
    BEENDET
}