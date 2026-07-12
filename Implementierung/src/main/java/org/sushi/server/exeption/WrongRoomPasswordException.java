package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn das Raum-Passwort falsch ist.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass ein Spieler
 * versucht, einem passwortgesicherten Raum beizutreten, aber das eingegebene
 * Passwort nicht korrekt ist.
 * </p>
 * <p>
 * Typische Anwendungsfaelle sind:
 * <ul>
 *   <li>Ein Spieler versucht, einem privaten Raum mit falschem Passwort beizutreten</li>
 *   <li>Ein Spieler gibt ein leeres Passwort fuer einen passwortgesicherten Raum ein</li>
 *   <li>Ein Spieler versucht, einem Raum mit einem abgelaufenen oder geaenderten Passwort beizutreten</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Lobby-Service verwendet,
 * um unberechtigten Zugang zu privaten Raeumen zu verhindern.
 * </p>
 * <p>
 * Da es sich um eine {@link RuntimeException} handelt, muss sie nicht
 * zwingend in einem try-catch-Block behandelt werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.LobbyService
 * @see org.sushi.server.controller.LobbyController
 * @see org.sushi.shared.model.SpielRaum
 * @see RoomException
 */
public class WrongRoomPasswordException extends RuntimeException {

    /**
     * Standardkonstruktor fuer eine WrongRoomPasswordException.
     */
    public WrongRoomPasswordException() {
        super();
    }

    /**
     * Konstruktor fuer eine WrongRoomPasswordException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public WrongRoomPasswordException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine WrongRoomPasswordException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public WrongRoomPasswordException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine WrongRoomPasswordException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public WrongRoomPasswordException(Throwable cause) {
        super(cause);
    }
}