package org.sushi.shared.dto;

import org.sushi.shared.enums.SpielerStatus;

/**
 * Data Transfer Object fuer einen Spieler.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um Spielerinformationen
 * zwischen Client und Server zu uebertragen. Es enthaelt den Benutzername,
 * den aktuellen Status und den Pfad zum Avatar-Bild des Spielers.
 * </p>
 *
 * @param benutzername Der Benutzername des Spielers
 * @param status Der Status des Spielers ({@link SpielerStatus})
 * @param avatarPath Der Pfad zum Avatar-Bild des Spielers
 *
 * @author SEP Gruppe 06
 * @version 2.0
 * @see SpielerStatus
 * @see org.sushi.shared.model.Spieler#toDto()
 */
public record SpielerDTO(
        String benutzername,
        SpielerStatus status,
        String avatarPath
) {
    /**
     * Konstruktor fuer einen SpielerDTO ohne Avatar-Pfad.
     * <p>
     * Dieser Konstruktor setzt den Avatar-Pfad auf null.
     * </p>
     *
     * @param benutzername Der Benutzername des Spielers
     * @param status Der Status des Spielers
     */
    public SpielerDTO(String benutzername, SpielerStatus status) {
        this(benutzername, status, null);
    }

    /**
     * Gibt den Benutzername des Spielers zurueck.
     *
     * @return Der Benutzername als String
     */
    public String getBenutzername() {
        return benutzername;
    }
}