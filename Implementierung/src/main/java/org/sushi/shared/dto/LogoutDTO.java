package org.sushi.shared.dto;

/**
 * DTO für die Abmeldung eines Benutzers.
 *
 * @param benutzername Der Name des Benutzers, qui se déconnecte.
 */
public record LogoutDTO(String benutzername) {
}
