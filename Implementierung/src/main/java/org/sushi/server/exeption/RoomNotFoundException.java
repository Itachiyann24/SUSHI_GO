package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn ein Raum nicht gefunden wurde.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass ein
 * angeforderter Raum im System nicht existiert oder nicht verfuegbar ist.
 * </p>
 * <p>
 * Typische Anwendungsfaelle sind:
 * <ul>
 *   <li>Ein Spieler versucht, einem Raum beizutreten, der nicht existiert</li>
 *   <li>Ein Spieler versucht, einen Raum zu loeschen, der nicht existiert</li>
 *   <li>Ein Spieler fragt den Status eines Raums ab, der nicht existiert</li>
 *   <li>Der Raum wurde bereits geschlossen oder geloescht</li>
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
 * @see InvalidRoomIdException
 * @see RoomException
 */
public class RoomNotFoundException extends RuntimeException {

    /**
     * Standardkonstruktor fuer eine RoomNotFoundException.
     */
    public RoomNotFoundException() {
        super();
    }

    /**
     * Konstruktor fuer eine RoomNotFoundException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public RoomNotFoundException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine RoomNotFoundException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public RoomNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine RoomNotFoundException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public RoomNotFoundException(Throwable cause) {
        super(cause);
    }
}