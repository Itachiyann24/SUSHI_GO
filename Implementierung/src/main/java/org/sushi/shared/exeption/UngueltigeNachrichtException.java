package org.sushi.shared.exeption;

/**
 * Exception, die geworfen wird, wenn eine Nachricht ungueltig ist.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass eine
 * Nachricht (z.B. Chat-Nachricht, Spiel-Nachricht oder System-Nachricht)
 * nicht den erforderlichen Validierungskriterien entspricht.
 * </p>
 * <p>
 * Typische Anwendungsfaelle sind:
 * <ul>
 *   <li>Die Nachricht ist leer oder null</li>
 *   <li>Die Nachricht enthaelt unerlaubte Zeichen</li>
 *   <li>Die Nachricht hat ein ungueltiges Format</li>
 *   <li>Die Nachricht ueberschreitet die maximale Laenge</li>
 *   <li>Der Absender der Nachricht ist unbekannt oder ungueltig</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich in der {@link org.sushi.shared.messages.Message}-Klasse
 * und im {@link org.sushi.server.service.ChatService} verwendet.
 * </p>
 * <p>
 * Da es sich um eine {@link RuntimeException} handelt, muss sie nicht
 * zwingend in einem try-catch-Block behandelt werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.shared.messages.Message
 * @see org.sushi.server.service.ChatService
 * @see org.sushi.client.execption.NachrichtUngueltigException
 */
public class UngueltigeNachrichtException extends RuntimeException {

    /**
     * Konstruktor fuer eine UngueltigeNachrichtException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund der Ungueltigkeit beschreibt
     */
    public UngueltigeNachrichtException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine UngueltigeNachrichtException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund der Ungueltigkeit beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public UngueltigeNachrichtException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine UngueltigeNachrichtException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public UngueltigeNachrichtException(Throwable cause) {
        super(cause);
    }
}