package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn eine Karte bereits uebertragen wurde.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass ein Spieler
 * versucht, eine Karte zu spielen oder zu uebertragen, die bereits in
 * diesem Zug verwendet oder weitergegeben wurde. Dies kann beispielsweise
 * der Fall sein, wenn:
 * <ul>
 *   <li>Ein Spieler versucht, die gleiche Karte zweimal in einem Zug zu spielen</li>
 *   <li>Eine Karte bereits an einen anderen Spieler weitergegeben wurde</li>
 *   <li>Die Karte bereits in der Auslage liegt</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Spielablauf verwendet, um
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
 * @see org.sushi.shared.model.Karte
 */
public class CardAlreadyTransferredException extends RuntimeException {

    /**
     * Konstruktor fuer eine CardAlreadyTransferredException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public CardAlreadyTransferredException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine CardAlreadyTransferredException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public CardAlreadyTransferredException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine CardAlreadyTransferredException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public CardAlreadyTransferredException(Throwable cause) {
        super(cause);
    }
}