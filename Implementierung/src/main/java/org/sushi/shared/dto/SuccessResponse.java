package org.sushi.shared.dto;

/**
 * Standard-Erfolgsantwort des Servers.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um erfolgreiche
 * Antworten vom Server an den Client zu uebertragen. Es enthaelt eine
 * Erfolgsmeldung und einen Erfolgsstatus (immer true).
 * </p>
 * <p>
 * Typische Verwendungszwecke sind:
 * <ul>
 *   <li>Erfolgreicher Login oder Registrierung</li>
 *   <li>Erfolgreiche Raumerstellung oder Beitritt</li>
 *   <li>Erfolgreiche Kartenwahl</li>
 *   <li>Erfolgreicher Spielstart</li>
 * </ul>
 * </p>
 *
 * @author Michel Ange Nji-Le
 * @version 1.0
 * @see ErrorResponse
 */
public record SuccessResponse(
    String message,
    boolean success
) {
    /**
     * Konstruktor fuer eine SuccessResponse mit einer Erfolgsmeldung.
     * <p>
     * Der Erfolgsstatus wird automatisch auf true gesetzt.
     * </p>
     *
     * @param message Die Erfolgsmeldung
     */
    public SuccessResponse(String message) {
        this(message, true);
    }
}