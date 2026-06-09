package org.sushi.shared.dto;

/**
 * DTO für die Bestenliste.
 *
 * @param benutzerName Der Benutzername des Spielers
 * @param anzahlGewonneneSpiele Anzahl der gewonnenen Spiele
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public record BestSpieler(
        String benutzerName,
        int anzahlGewonneneSpiele
) {
}