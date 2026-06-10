package org.sushi.shared.dto;

/**
 * DTO für die Löschung eines Spielraums.
 *
 * @param raumName Der Name des zu löschenden Raums
 * @param host Der Benutzername des Hosts (nur Host darf löschen)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public record DeleteRoomDTO(
        String raumName,
        String host
) {
}