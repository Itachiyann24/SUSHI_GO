package org.sushi.client.execption;

/**
 * Exception, die geworfen wird, wenn eine Verbindung zum Server fehlgeschlagen ist.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass die
 * Kommunikation mit dem Server nicht moeglich ist. Dies kann verschiedene
 * Ursachen haben, wie zum Beispiel:
 * <ul>
 *   <li>Der Server ist nicht erreichbar</li>
 *   <li>Netzwerkprobleme</li>
 *   <li>Zeitueberschreitung bei der Verbindungsaufnahme</li>
 *   <li>Der Server antwortet nicht</li>
 * </ul>
 * </p>
 * <p>
 * Da es sich um eine {@link RuntimeException} handelt, muss sie nicht
 * zwingend in einem try-catch-Block behandelt werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.client.network.ClientVerbindung
 */
public class VerbindungsFehlgeschlagenException extends RuntimeException {

    /**
     * Standardkonstruktor fuer eine VerbindungsFehlgeschlagenException.
     */
    public VerbindungsFehlgeschlagenException() {
        super();
    }

    /**
     * Konstruktor fuer eine VerbindungsFehlgeschlagenException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Verbindungsfehlers beschreibt
     */
    public VerbindungsFehlgeschlagenException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine VerbindungsFehlgeschlagenException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Verbindungsfehlers beschreibt
     * @param cause Die zugrundeliegende Ursache des Fehlers
     */
    public VerbindungsFehlgeschlagenException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine VerbindungsFehlgeschlagenException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache des Fehlers
     */
    public VerbindungsFehlgeschlagenException(Throwable cause) {
        super(cause);
    }
}