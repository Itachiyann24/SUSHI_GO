package org.sushi.shared.dto;

/**
 * DTO fuer den Start eines Spiels.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Informationen
 * fuer den Start eines Spiels in einem Raum vom Client an den Server
 * zu uebertragen. Es enthaelt den Raumnamen und den Host, der zur
 * Autorisierung des Spielstarts benoetigt wird.
 * </p>
 *
 * @param raumName Der Name des Raums, in dem das Spiel gestartet werden soll
 * @param host Der Benutzername des Hosts (nur Host darf starten)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.LobbyService#starteSpiel(String, String)
 * @see org.sushi.server.network.RoomHandler
 */
public record StartGameDTO(
        String raumName,
        String host
) {
}