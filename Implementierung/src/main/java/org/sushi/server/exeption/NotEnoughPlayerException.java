package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn nicht genuegend Spieler vorhanden sind.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass eine Aktion
 * nicht durchgefuehrt werden kann, weil die Mindestanzahl an Spielern
 * nicht erreicht wurde.
 * </p>
 * <p>
 * Typische Anwendungsfaelle sind:
 * <ul>
 *   <li>Ein Spiel kann nicht gestartet werden, weil weniger als 2 Spieler im Raum sind</li>
 *   <li>Ein Raum kann nicht erstellt werden, ohne dass ein Host vorhanden ist</li>
 *   <li>Eine Runde kann nicht fortgesetzt werden, weil Spieler fehlen</li>
 *   <li>Ein Bot kann nicht hinzugefuegt werden, weil die Spieleranzahl bereits 5 betraegt</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Lobby- und Spiel-Service verwendet,
 * um Aktionen mit unzureichender Spieleranzahl zu verhindern.
 * </p>
 * <p>
 * Da es sich um eine {@link RuntimeException} handelt, muss sie nicht
 * zwingend in einem try-catch-Block behandelt werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.LobbyService
 * @see org.sushi.server.service.SpielService
 * @see org.sushi.server.controller.LobbyController
 * @see org.sushi.server.controller.SpielController
 * @see GameNotStartableException
 */
public class NotEnoughPlayerException extends RuntimeException {

    /**
     * Konstruktor fuer eine NotEnoughPlayerException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public NotEnoughPlayerException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine NotEnoughPlayerException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public NotEnoughPlayerException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine NotEnoughPlayerException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public NotEnoughPlayerException(Throwable cause) {
        super(cause);
    }
}