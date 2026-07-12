package org.sushi.shared.dto;

/**
 * DTO fuer die Anfrage zum Entfernen eines Bots.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Informationen
 * fuer das Entfernen eines Bots aus einem Spielraum vom Client an den
 * Server zu uebertragen.
 * </p>
 *
 * @param raumName Der Name des Raums
 * @param host Der Benutzername des Hosts (Autorisierung)
 * @param botName Der Name des zu entfernenden Bots
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.LobbyService#removeBot(String, String, String)
 * @see org.sushi.server.network.RemoveBotHandler
 */
public record RemoveBotDTO(
        String raumName,
        String host,
        String botName
) {
}