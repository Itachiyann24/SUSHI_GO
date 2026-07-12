package org.sushi.shared.dto;

/**
 * DTO fuer die Bestenliste.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um Informationen
 * ueber einen Spieler in der Bestenliste zu uebertragen.
 * Es enthaelt den Benutzername und die Anzahl der gewonnenen Spiele.
 * </p>
 *
 * @param benutzerName Der Benutzername des Spielers
 * @param anzahlGewonneneSpiele Anzahl der gewonnenen Spiele
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.BestSpielerService
 * @see org.sushi.server.network.BestSpielerHandler
 */
public record BestSpieler(
        String benutzerName,
        int anzahlGewonneneSpiele
) {
}