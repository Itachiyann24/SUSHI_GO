package org.sushi.shared.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object fuer einen Spielraum.
 * <p>
 * Dieses DTO wird fuer die Kommunikation zwischen Client und Server
 * verwendet, um Informationen ueber einen Spielraum zu uebertragen.
 * </p>
 *
 * @param name Der Name des Spielraums
 * @param maxSpieler Die maximale Anzahl der Spieler (2-5)
 * @param host Der Host (Ersteller) des Spielraums
 * @param spielerList Die Liste der Spieler im Raum
 * @param isPrivat Ob der Raum passwortgeschuetzt ist
 * @param passwort Das Passwort des Raums (null bei oeffentlichen Raeumen)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielerDTO
 * @see org.sushi.shared.model.Spielraum
 */
public record SpielRaumDTO(
        String name,
        int maxSpieler,
        SpielerDTO host,
        ArrayList<SpielerDTO> spielerList,
        boolean isPrivat,
        String passwort
) {

    /**
     * Konstruktor fuer oeffentliche Raeume (ohne Passwort).
     *
     * @param name Der Name des Spielraums
     * @param maxSpieler Die maximale Anzahl der Spieler
     * @param host Der Host des Spielraums
     * @param spielerList Die Liste der Spieler im Raum
     * @param isPrivat Ob der Raum passwortgeschuetzt ist (immer false bei diesem Konstruktor)
     */
    public SpielRaumDTO(String name, int maxSpieler, SpielerDTO host, ArrayList<SpielerDTO> spielerList, boolean isPrivat) {
        this(name, maxSpieler, host, spielerList, isPrivat, null);
    }

    /**
     * Vereinfachter Konstruktor fuer die Erstellung eines neuen Spielraums.
     * <p>
     * Die Spielerliste wird automatisch als leere ArrayList erstellt.
     * </p>
     *
     * @param name Der Name des Spielraums
     * @param maxSpieler Die maximale Anzahl der Spieler
     * @param host Der Host des Spielraums
     * @param isPrivat Ob der Raum passwortgeschuetzt ist
     * @param passwort Das Passwort des Raums (null bei oeffentlichen Raeumen)
     */
    public SpielRaumDTO(String name, int maxSpieler, SpielerDTO host, boolean isPrivat, String passwort) {
        this(name, maxSpieler, host, new ArrayList<>(), isPrivat, passwort);
    }


}