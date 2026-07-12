package org.sushi.shared.dto;

/**
 * DTO fuer die Loeschung eines Spielraums.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Informationen
 * fuer das Loeschen eines Spielraums vom Client an den Server zu uebertragen.
 * Es enthaelt den Namen des zu loeschenden Raums und den Host,
 * der zur Autorisierung der Loeschung benoetigt wird.
 * </p>
 *
 * @param raumName Der Name des zu loeschenden Raums
 * @param host Der Benutzername des Hosts (nur Host darf loeschen)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.LobbyService#loescheSpielraum(String, String)
 * @see org.sushi.server.network.RoomHandler
 */
public record DeleteRoomDTO(
        String raumName,
        String host
) {
}