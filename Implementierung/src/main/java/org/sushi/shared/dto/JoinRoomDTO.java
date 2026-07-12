package org.sushi.shared.dto;

/**
 * DTO fuer das Beitreten zu einem Spielraum.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Informationen
 * fuer das Beitreten zu einem Spielraum vom Client an den Server
 * zu uebertragen. Es enthaelt den Raumnamen, den Benutzername des
 * Spielers und optional ein Passwort fuer private Raeume.
 * </p>
 *
 * @param raumName Der Name des Spielraums
 * @param benutzername Der Benutzername des Spielers
 * @param passwort Optionales Passwort (fuer private Raeume)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.LobbyService#beitreten(String, String, String)
 * @see org.sushi.server.network.RoomHandler
 */
public record JoinRoomDTO(
        String raumName,
        String benutzername,
        String passwort
) {
}