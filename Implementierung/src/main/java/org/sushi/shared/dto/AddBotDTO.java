package org.sushi.shared.dto;

/**
 * DTO für die Anfrage zum Hinzufügen eines Bots.
 *
 * @param raumName Der Name des Raums
 * @param host Der Benutzername des Hosts (Autorisierung)
 * @param botType Der Typ des Bots ("Einfach" oder "Komplex")
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public record AddBotDTO(
        String raumName,
        String host,
        String botType
) {
}
