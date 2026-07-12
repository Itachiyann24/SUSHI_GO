package org.sushi.shared.enums;

/**
 * Moegliche Status der Spieler.
 * <p>
 * Diese Enumeration definiert alle verfuegbaren Status, die ein Spieler
 * im Sushi Go!-System annehmen kann. Der Status wird verwendet, um
 * den aktuellen Zustand eines Spielers zu verfolgen und entsprechende
 * Aktionen zu ermoeglichen oder einzuschraenken.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.shared.model.Spieler
 * @see org.sushi.shared.dto.SpielerDTO
 */
public enum SpielerStatus {

    /**
     * Spieler ist online und verfuegbar.
     * <p>
     * Der Spieler ist eingeloggt, aber nicht in einem Spiel oder Raum.
     * Kann der Lobby beitreten oder einen Raum erstellen/beitreten.
     * </p>
     */
    ONLINE,

    /**
     * Spieler ist offline.
     * <p>
     * Der Spieler ist nicht eingeloggt oder nicht erreichbar.
     * </p>
     */
    OFFLINE,

    /**
     * Spieler befindet sich aktiv in einem laufenden Spiel.
     * <p>
     * Der Spieler nimmt an einem aktiven Spiel teil und kann
     * Karten waehlen.
     * </p>
     */
    IM_SPIEL,

    /**
     * Spieler befindet sich in einem Spielraum (Lobby/Warteraum).
     * <p>
     * Der Spieler ist in einem Raum, wartet auf den Spielstart
     * oder befindet sich im Warteraum.
     * </p>
     */
    IM_SPIELRAUM,

    /**
     * Spieler ist aktiv.
     * <p>
     * Allgemeiner aktiver Status fuer verschiedene Zustande.
     * </p>
     */
    ACTIVE,

    /**
     * Spieler ist inaktiv.
     * <p>
     * Allgemeiner inaktiver Status fuer verschiedene Zustande.
     * </p>
     */
    INACTIVE
}