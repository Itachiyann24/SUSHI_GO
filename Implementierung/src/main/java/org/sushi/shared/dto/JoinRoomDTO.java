package org.sushi.shared.dto;

/**
 * DTO für das Beitreten zu einem Spielraum.
 *
 * @param raumName Der Name des Spielraums
 * @param benutzername Der Benutzername des Spielers
 * @param passwort Optionales Passwort (für private Räume)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public record JoinRoomDTO(
        String raumName,
        String benutzername,
        String passwort
) {
}