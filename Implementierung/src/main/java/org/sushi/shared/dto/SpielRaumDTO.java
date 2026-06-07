package org.sushi.shared.dto;

import java.util.ArrayList;

/**
 * Data Transfer Object für einen Spielraum.
 *
 * Dieses DTO wird für die Kommunikation zwischen Client und Server
 * verwendet, um Informationen über einen Spielraum zu übertragen.
 *
 * @param name Der Name des Spielraums
 * @param maxSpieler Die maximale Anzahl der Spieler (2-5)
 * @param host Der Host (Ersteller) des Spielraums
 * @param spielerList Die Liste der Spieler im Raum
 * @param isPrivat Ob der Raum passwortgeschützt ist
 * @param passwort Das Passwort des Raums (null bei öffentlichen Räumen)
 *
 * @author SEP Gruppe 06
 * @version 1.0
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
     * Konstruktor für öffentliche Räume (ohne Passwort).
     *
     * @param name Der Name des Spielraums
     * @param maxSpieler Die maximale Anzahl der Spieler
     * @param host Der Host des Spielraums
     * @param spielerList Die Liste der Spieler im Raum
     * @param isPrivat Ob der Raum passwortgeschützt ist (immer false bei diesem Konstruktor)
     */
    public SpielRaumDTO(String name, int maxSpieler, SpielerDTO host, ArrayList<SpielerDTO> spielerList, boolean isPrivat) {
        this(name, maxSpieler, host, spielerList, isPrivat, null);
    }

    /**
     * Vereinfachter Konstruktor für die Erstellung eines neuen Spielraums.
     * Die Spielerliste wird automatisch als leere ArrayList erstellt.
     *
     * @param name Der Name des Spielraums
     * @param maxSpieler Die maximale Anzahl der Spieler
     * @param host Der Host des Spielraums
     * @param isPrivat Ob der Raum passwortgeschützt ist
     * @param passwort Das Passwort des Raums (null bei öffentlichen Räumen)
     */
    public SpielRaumDTO(String name, int maxSpieler, SpielerDTO host, boolean isPrivat, String passwort) {
        this(name, maxSpieler, host, new ArrayList<>(), isPrivat, passwort);
    }
}