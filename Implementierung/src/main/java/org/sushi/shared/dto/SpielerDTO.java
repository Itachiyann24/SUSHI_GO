package org.sushi.shared.dto;

import org.sushi.shared.enums.SpielerStatus;

/**
 * Data Transfer Object für einen Spieler.
 *
 * @param benutzername Der Benutzername des Spielers
 * @param status Der Status des Spielers
 * @param avatarPath Der Pfad zum Avatar-Bild des Spielers
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public record SpielerDTO(
        String benutzername,
        SpielerStatus status,
        String avatarPath
) {
    public SpielerDTO(String benutzername, SpielerStatus status) {
        this(benutzername, status, null);
    }

    public String getBenutzername() {
        return benutzername;
    }
}