package org.sushi.shared.dto;

/**
 * DTO fuer die Erstellung eines neuen Spielraums.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Informationen
 * fuer die Erstellung eines neuen Spielraums vom Client an den Server
 * zu uebertragen.
 * </p>
 *
 * @param raumName Der Name des neuen Raums
 * @param passwort Optionales Passwort (leer = oeffentlicher Raum)
 * @param maxSpieler Maximale Anzahl der Spieler (2-5)
 * @param timer Timer-Einstellung in Sekunden (15, 30, 60 oder 0 fuer unbegrenzt)
 * @param host Der Benutzername des Hosts (Raumersteller)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.LobbyService#erstelleSpielraum(String, int, String, Spieler, int)
 * @see org.sushi.server.network.RoomHandler
 */
public record ErstelleRaumDTO(
        String raumName,
        String passwort,
        int maxSpieler,
        int timer,
        String host
) {
}