package org.sushi.shared.dto;

/**
 * DTO für die Erstellung eines neuen Spielraums.
 *
 * @param raumName Der Name des neuen Raums
 * @param passwort Optionales Passwort (leer = öffentlicher Raum)
 * @param maxSpieler Maximale Anzahl der Spieler (2-5)
 * @param host Der Benutzername des Hosts (Raumersteller)
 */
public record ErstelleRaumDTO(
        String raumName,
        String passwort,
        int maxSpieler,
        int timer,
        String host
) {}