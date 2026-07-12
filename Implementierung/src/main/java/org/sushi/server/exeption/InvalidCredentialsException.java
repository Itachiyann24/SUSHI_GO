package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn die Anmeldeinformationen ungueltig sind.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass die
 * vom Benutzer eingegebenen Login-Daten (Benutzername und/oder Passwort)
 * nicht korrekt sind oder nicht im System existieren.
 * </p>
 * <p>
 * Typische Anwendungsfaelle sind:
 * <ul>
 *   <li>Falscher Benutzername</li>
 *   <li>Falsches Passwort</li>
 *   <li>Benutzer existiert nicht im System</li>
 *   <li>Konto wurde geloescht oder deaktiviert</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Authentifizierungs-Service verwendet,
 * um fehlgeschlagene Login-Versuche zu behandeln.
 * </p>
 * <p>
 * Da es sich um eine {@link RuntimeException} handelt, muss sie nicht
 * zwingend in einem try-catch-Block behandelt werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.AuthService
 * @see org.sushi.server.controller.AuthController
 * @see AccountNotActivatedException
 * @see AuthentificationException
 */
public class InvalidCredentialsException extends RuntimeException {

    /**
     * Konstruktor fuer eine InvalidCredentialsException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public InvalidCredentialsException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine InvalidCredentialsException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public InvalidCredentialsException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine InvalidCredentialsException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public InvalidCredentialsException(Throwable cause) {
        super(cause);
    }
}