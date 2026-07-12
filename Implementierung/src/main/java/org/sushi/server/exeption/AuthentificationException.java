package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn ein Authentifizierungsfehler auftritt.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass die
 * Authentifizierung eines Benutzers fehlgeschlagen ist. Dies kann
 * verschiedene Ursachen haben, wie zum Beispiel:
 * <ul>
 *   <li>Ungueltiger Benutzername oder Passwort</li>
 *   <li>Abgelaufene Session</li>
 *   <li>Ungueltiger oder fehlender Authentifizierungs-Token</li>
 *   <li>Konto wurde gesperrt</li>
 * </ul>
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
 */
public class AuthentificationException extends RuntimeException {

    /**
     * Konstruktor fuer eine AuthentificationException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Authentifizierungsfehlers beschreibt
     */
    public AuthentificationException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine AuthentificationException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Authentifizierungsfehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public AuthentificationException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine AuthentificationException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public AuthentificationException(Throwable cause) {
        super(cause);
    }
}