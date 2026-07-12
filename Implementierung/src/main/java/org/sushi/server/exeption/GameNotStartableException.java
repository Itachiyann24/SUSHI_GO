package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn ein Spiel nicht gestartet werden kann.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass ein Spiel
 * aufgrund von ungueltigen Bedingungen nicht gestartet werden kann.
 * Dies kann beispielsweise der Fall sein, wenn:
 * <ul>
 *   <li>Nicht genuegend Spieler im Raum sind (min. 2 Spieler erforderlich)</li>
 *   <li>Der Raum bereits ein laufendes Spiel hat</li>
 *   <li>Der Host nicht im Raum ist</li>
 *   <li>Die Spielerliste ungueltig ist</li>
 *   <li>Der Raum nicht existiert</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Lobby- und Spiel-Service verwendet,
 * um ungueltige Spielstart-Anfragen abzuweisen.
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
 * @see GameAlreadyRunningException
 */
public class GameNotStartableException extends RuntimeException {

    /**
     * Standardkonstruktor fuer eine GameNotStartableException.
     */
    public GameNotStartableException() {
        super();
    }

    /**
     * Konstruktor fuer eine GameNotStartableException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public GameNotStartableException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine GameNotStartableException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public GameNotStartableException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine GameNotStartableException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public GameNotStartableException(Throwable cause) {
        super(cause);
    }
}