package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn eine ungueltige Raum-ID verwendet wird.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass die
 * angegebene Raum-ID nicht existiert, ungueltig ist oder nicht den
 * erwarteten Anforderungen entspricht.
 * </p>
 * <p>
 * Typische Anwendungsfaelle sind:
 * <ul>
 *   <li>Die Raum-ID existiert nicht im System</li>
 *   <li>Die Raum-ID ist null oder leer</li>
 *   <li>Die Raum-ID hat ein ungueltiges Format</li>
 *   <li>Der Raum wurde bereits geloescht</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Lobby- und Spiel-Service verwendet,
 * um ungueltige Raum-Referenzen zu behandeln.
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
 * @see org.sushi.shared.model.SpielRaum
 */
public class InvalidRoomIdException extends RuntimeException {

    /**
     * Konstruktor fuer eine InvalidRoomIdException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public InvalidRoomIdException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine InvalidRoomIdException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public InvalidRoomIdException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine InvalidRoomIdException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public InvalidRoomIdException(Throwable cause) {
        super(cause);
    }
}