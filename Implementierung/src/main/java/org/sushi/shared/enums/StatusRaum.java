package org.sushi.shared.enums;

/**
 * Status eines Spielraums.
 * <p>
 * Diese Enumeration definiert die moeglichen Status eines Spielraums
 * im Sushi Go!-System. Sie wird verwendet, um den aktuellen Zustand
 * eines Raums zu verfolgen und entsprechende Aktionen zu ermoeglichen
 * oder einzuschraenken.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.shared.model.Spielraum
 * @see org.sushi.server.service.LobbyService
 */
public enum StatusRaum {

    /**
     * Raum wartet auf Spieler.
     * <p>
     * Der Raum ist geoeffnet und nimmt Spieler auf.
     * Es kann beigetreten werden, solange der Raum nicht voll ist.
     * Ein Spiel kann noch nicht gestartet werden, wenn weniger als
     * 2 Spieler im Raum sind.
     * </p>
     */
    WARTEND,

    /**
     * Raum ist im Spiel (Spiel laeuft).
     * <p>
     * Ein aktives Spiel findet im Raum statt.
     * Neue Spieler koennen nicht beitreten.
     * Die Spieler im Raum sind aktiv am Spiel beteiligt.
     * </p>
     */
    LAUFEND,

    /**
     * Spiel ist beendet.
     * <p>
     * Das Spiel wurde abgeschlossen. Der Gewinner wurde ermittelt.
     * Der Raum kann entweder geschlossen oder fuer ein neues Spiel
     * zurueckgesetzt werden.
     * </p>
     */
    BEENDET
}