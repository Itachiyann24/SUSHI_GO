package org.sushi.shared.dto;

public record RegisterDTO(
        String vorName,
        String nachName,
        String email,
        String benutzerName,
        String passwort,
        String avatarPath
) {
}
