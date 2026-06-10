package org.sushi.shared.dto;

/**
 * DTO für den Start eines Spiels.
 *
 * @param raumName Der Name des Raums, in dem das Spiel gestartet werden soll
 * @param host Der Benutzername des Hosts (nur Host darf starten)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public record StartGameDTO(
        String raumName,
        String host
) {
}