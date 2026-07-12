package org.sushi.server.exeption;

/**
 * Generische Exception fuer Spiel-bezogene Fehler.
 * <p>
 * Diese Laufzeit-Exception dient als Basis-Exception fuer alle
 * spielbezogenen Fehler im System. Sie kann verwendet werden, um
 * verschiedene Arten von Spielfehlern zu kapseln und einheitlich
 * zu behandeln.
 * </p>
 * <p>
 * Typische Verwendungszwecke sind:
 * <ul>
 *   <li>Ungueltige Spielzuege</li>
 *   <li>Fehler bei der Spielinitialisierung</li>
 *   <li>Inkonsistenzen im Spielzustand</li>
 *   <li>Allgemeine Spiellogik-Fehler</li>
 * </ul>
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
 * @see CardAlreadyTransferredException
 * @see CardNotFoundException
 * @see GameAlreadyRunningException
 */
public class GameException extends RuntimeException {

    /**
     * Konstruktor fuer eine GameException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public GameException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine GameException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public GameException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine GameException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public GameException(Throwable cause) {
        super(cause);
    }
}