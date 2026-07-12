package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn eine Karte nicht gefunden wurde.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass eine
 * angeforderte Karte im System nicht existiert oder nicht verfuegbar ist.
 * Dies kann beispielsweise der Fall sein, wenn:
 * <ul>
 *   <li>Ein Spieler versucht, eine Karte zu spielen, die nicht in seiner Hand ist</li>
 *   <li>Eine Karte mit einer bestimmten ID nicht im Kartendeck existiert</li>
 *   <li>Auf eine Karte zugegriffen wird, die bereits aus dem Spiel entfernt wurde</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Spielablauf verwendet, um
 * ungueltige Kartenreferenzen zu behandeln.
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
 * @see CardAlreadyTransferredException
 */
public class CardNotFoundException extends RuntimeException {

    /**
     * Standardkonstruktor fuer eine CardNotFoundException.
     */
    public CardNotFoundException() {
        super();
    }

    /**
     * Konstruktor fuer eine CardNotFoundException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public CardNotFoundException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine CardNotFoundException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public CardNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine CardNotFoundException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public CardNotFoundException(Throwable cause) {
        super(cause);
    }
}