package org.sushi.shared.dto;

/**
 * DTO fuer Benachrichtigungen.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um Benachrichtigungen
 * vom Server an den Client zu uebertragen. Es enthaelt Informationen
 * ueber den Typ der Benachrichtigung, den Inhalt und den Empfaenger.
 * </p>
 * <p>
 * Typische Benachrichtigungen sind:
 * <ul>
 *   <li>Spielstart-Benachrichtigungen</li>
 *   <li>Rundenbeginn-Benachrichtigungen</li>
 *   <li>Kartenwahl-Benachrichtigungen</li>
 *   <li>Punktestand-Benachrichtigungen</li>
 *   <li>Spielende-Benachrichtigungen</li>
 *   <li>Raum-Ereignis-Benachrichtigungen</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.BenachrichtigungService
 */
public class BanachrichtigungDTO {

    // TODO: Felder fuer Benachrichtigungen hinzufuegen:
    // - String typ (z.B. "SPIEL_START", "RUNDE", "KARTENWAHL", "PUNKTE", "SPIEL_ENDE")
    // - String nachricht
    // - String empfaenger
    // - String raumName
    // - LocalDateTime timestamp
    // - Map<String, Object> zusatzDaten

    /**
     * Standardkonstruktor fuer das BanachrichtigungDTO.
     */
    public BanachrichtigungDTO() {
        // Standardkonstruktor
    }
}