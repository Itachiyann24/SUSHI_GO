package org.sushi.shared.dto;

/**
 * DTO fuer die Registrierung eines neuen Spielers.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Registrierungsdaten
 * eines neuen Spielers vom Client an den Server zu uebertragen.
 * Es enthaelt alle persoenlichen Daten, die fuer die Erstellung eines
 * Benutzerkontos benoetigt werden.
 * </p>
 *
 * @param vorName Der Vorname des Spielers
 * @param nachName Der Nachname des Spielers
 * @param email Die E-Mail-Adresse des Spielers
 * @param benutzerName Der gewuenschte Benutzername
 * @param passwort Das Passwort des Spielers (wird gehasht gespeichert)
 * @param avatarPath Der Pfad zum ausgewaehlten Avatar-Bild
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.AuthService#register(RegisterDTO)
 * @see org.sushi.server.network.authentification.RegisterHandler
 */
public record RegisterDTO(
        String vorName,
        String nachName,
        String email,
        String benutzerName,
        String passwort,
        String avatarPath
) {
}