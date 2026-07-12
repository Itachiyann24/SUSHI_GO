package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn ein Benutzer nicht gefunden wurde.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass ein
 * angeforderter Benutzer im System nicht existiert. Dies kann verschiedene
 * Ursachen haben, wie zum Beispiel:
 * <ul>
 *   <li>Der Benutzername existiert nicht in der Datenbank</li>
 *   <li>Die E-Mail-Adresse ist nicht registriert</li>
 *   <li>Der Benutzer wurde geloescht oder deaktiviert</li>
 *   <li>Die Benutzer-ID ist ungueltig</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Authentifizierungs-Service verwendet,
 * um auf nicht existierende Benutzer hinzuweisen.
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
 * @see org.sushi.shared.model.Spieler
 * @see UserAlreadyExistsException
 */
public class UserNotFoundException extends RuntimeException {

    /**
     * Konstruktor fuer eine UserNotFoundException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public UserNotFoundException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine UserNotFoundException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public UserNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine UserNotFoundException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public UserNotFoundException(Throwable cause) {
        super(cause);
    }
}