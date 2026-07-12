package org.sushi.shared.dto;

/**
 * DTO fuer die Auswahl einer Karte durch einen Spieler.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Informationen
 * fuer die Kartenwahl eines Spielers vom Client an den Server
 * zu uebertragen. Es enthaelt die Raum- und Spielerinformationen,
 * die ausgewaehlte Karte sowie die aktuelle Runde und den aktuellen Zug.
 * </p>
 *
 * @param raumName Der Name des Spielraums
 * @param spielerName Der Name des Spielers
 * @param kartenIndex Der Index der gewaehlten Karte in der Hand
 * @param kartenName Der Name der gewaehlten Karte
 * @param runde Die aktuelle Runde
 * @param zug Der aktuelle Zug
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.SpielService#waehleKarte(String, String, String, int, int)
 * @see org.sushi.server.network.KartenWahlHandler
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