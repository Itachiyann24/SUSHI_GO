package org.sushi.shared.dto;

/**
 * DTO für die Auswahl einer Karte durch einen Spieler.
 * Wird vom Client an den Server gesendet.
 *
 * @param raumName Der Name des Spielraums
 * @param spielerName Der Name des Spielers
 * @param kartenIndex Der Index der gewählten Karte in der Hand (0-basiert)
 * @param kartenName Der Name der gewählten Karte
 * @param runde Die aktuelle Runde (1-3)
 * @param zug Der aktuelle Zug (1-X)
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