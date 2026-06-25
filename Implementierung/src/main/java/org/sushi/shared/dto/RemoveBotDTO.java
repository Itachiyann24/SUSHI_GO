package org.sushi.shared.dto;

/**
 * DTO für die Anfrage zum Entfernen eines Bots.
 *
 * @param raumName Der Name des Raums
 * @param host Der Benutzername des Hosts (Autorisierung)
 * @param botName Der Name des zu entfernenden Bots
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public record RemoveBotDTO(
        String raumName,
        String host,
        String botName
) {
}
