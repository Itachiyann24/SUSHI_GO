package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn ein Spielzug ungueltig ist.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass ein Spieler
 * versucht, einen ungueltigen Zug auszufuehren. Dies kann verschiedene
 * Ursachen haben, wie zum Beispiel:
 * <ul>
 *   <li>Es ist nicht der Zug des Spielers</li>
 *   <li>Der Spieler hat bereits einen Zug in dieser Runde gemacht</li>
 *   <li>Der Spieler versucht, eine Karte zu spielen, die er nicht besitzt</li>
 *   <li>Der Zug wurde bereits abgeschlossen</li>
 *   <li>Der Zug ist in der aktuellen Spielphase nicht erlaubt</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Spiel-Service verwendet, um
 * ungueltige Spielzuege zu verhindern.
 * </p>
 * <p>
 * Da es sich um eine {@link RuntimeException} handelt, muss sie nicht
 * zwingend in einem try-catch-Block behandelt werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.SpielService
 * @see org.sushi.server.controller.SpielController
 * @see org.sushi.shared.model.SpielSession
 * @see GameException
 */
public class TurnException extends RuntimeException {

    /**
     * Standardkonstruktor fuer eine TurnException.
     */
    public TurnException() {
        super();
    }

    /**
     * Konstruktor fuer eine TurnException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public TurnException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine TurnException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public TurnException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine TurnException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public TurnException(Throwable cause) {
        super(cause);
    }
}