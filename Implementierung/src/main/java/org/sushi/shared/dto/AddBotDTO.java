package org.sushi.shared.dto;

/**
 * DTO fuer die Anfrage zum Hinzufuegen eines Bots.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Informationen
 * fuer das Hinzufuegen eines Bots zu einem Spielraum vom Client
 * an den Server zu uebertragen.
 * </p>
 *
 * @param raumName Der Name des Raums
 * @param host Der Benutzername des Hosts (Autorisierung)
 * @param botType Der Typ des Bots ("Einfach" oder "Komplex")
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.LobbyService#addBot(String, String, String)
 * @see org.sushi.server.network.AddBotHandler
 */
public record AddBotDTO(
        String raumName,
        String host,
        String botType
) {
}