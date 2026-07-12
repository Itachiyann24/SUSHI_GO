package org.sushi.shared.dto;

/**
 * Standard-Fehlerantwort des Servers.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um Fehlermeldungen
 * vom Server an den Client zu uebertragen. Es enthaelt eine
 * Fehlermeldung und einen Erfolgsstatus (immer false).
 * </p>
 * <p>
 * Typische Verwendungszwecke sind:
 * <ul>
 *   <li>Login-Fehler (falsches Passwort, Benutzer nicht gefunden)</li>
 *   <li>Registrierungs-Fehler (Benutzername bereits vergeben)</li>
 *   <li>Raum-Fehler (Raum nicht gefunden, voll, falsches Passwort)</li>
 *   <li>Spiel-Fehler (ungueltige Kartenwahl, Spiel nicht gestartet)</li>
 * </ul>
 * </p>
 *
 * @author Michel Ange Nji-Le
 * @version 1.0
 * @see SuccessResponse
 */
public record ErrorResponse(
    String message,
    boolean success
) {
    /**
     * Konstruktor fuer eine ErrorResponse mit einer Fehlermeldung.
     * <p>
     * Der Erfolgsstatus wird automatisch auf false gesetzt.
     * </p>
     *
     * @param message Die Fehlermeldung
     */
    public ErrorResponse(String message) {
        this(message, false);
    }
}