package org.sushi.shared.dto;

/**
 * DTO für die Auswahl einer Karte durch einen Spieler.
 *
 * @param raumName Der Name des Spielraums
 * @param spielerName Der Name des Spielers
 * @param kartenIndex Der Index der gewählten Karte
 * @param kartenName Der Name der gewählten Karte
 * @param runde Die aktuelle Runde
 * @param zug Der aktuelle Zug
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public record KartenWahlDTO(
        String raumName,
        String spielerName,
        int kartenIndex,
        String kartenName,
        int runde,
        int zug
) {
}