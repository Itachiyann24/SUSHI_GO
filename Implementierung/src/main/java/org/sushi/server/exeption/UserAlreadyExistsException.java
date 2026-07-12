package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn ein Benutzer bereits existiert.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass ein
 * Benutzer mit demselben Benutzernamen oder derselben E-Mail-Adresse
 * bereits im System registriert ist.
 * </p>
 * <p>
 * Typische Anwendungsfaelle sind:
 * <ul>
 *   <li>Ein Benutzer versucht, sich mit einem bereits vergebenen Benutzernamen zu registrieren</li>
 *   <li>Ein Benutzer versucht, sich mit einer bereits registrierten E-Mail-Adresse zu registrieren</li>
 *   <li>Ein Benutzer versucht, einen bereits existierenden Benutzernamen zu aktualisieren</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Authentifizierungs-Service verwendet,
 * um doppelte Benutzerregistrierungen zu verhindern.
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
 */
public class UserAlreadyExistsException extends RuntimeException {

    /**
     * Standardkonstruktor fuer eine UserAlreadyExistsException.
     */
    public UserAlreadyExistsException() {
        super();
    }

    /**
     * Konstruktor fuer eine UserAlreadyExistsException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public UserAlreadyExistsException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine UserAlreadyExistsException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public UserAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine UserAlreadyExistsException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public UserAlreadyExistsException(Throwable cause) {
        super(cause);
    }
}