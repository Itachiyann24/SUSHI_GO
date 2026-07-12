package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn ein Benutzerkonto noch nicht aktiviert ist.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass ein Benutzer
 * versucht, sich anzumelden oder Aktionen durchzufuehren, obwohl sein Konto
 * noch nicht aktiviert wurde. Dies kann beispielsweise der Fall sein, wenn:
 * <ul>
 *   <li>Der Benutzer sich registriert, aber den Aktivierungslink noch nicht bestaetigt hat</li>
 *   <li>Der Benutzer versucht, sich anzumelden, bevor die E-Mail-Adresse verifiziert wurde</li>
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
 */
public class AccountNotActivatedException extends RuntimeException {

    /**
     * Standardkonstruktor fuer eine AccountNotActivatedException.
     */
    public AccountNotActivatedException() {
        super();
    }

    /**
     * Konstruktor fuer eine AccountNotActivatedException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund der Ausnahme beschreibt
     */
    public AccountNotActivatedException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine AccountNotActivatedException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund der Ausnahme beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public AccountNotActivatedException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine AccountNotActivatedException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public AccountNotActivatedException(Throwable cause) {
        super(cause);
    }
}