package org.sushi.client.execption;

/**
 * Exception, die geworfen wird, wenn eine Nachricht ungueltig ist.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass eine
 * Chat-Nachricht oder andere Nachricht nicht den erforderlichen
 * Validierungskriterien entspricht. Sie kann beispielsweise geworfen werden,
 * wenn eine Nachricht leer ist, unerlaubte Zeichen enthaelt oder
 * das Format nicht korrekt ist.
 * </p>
 * <p>
 * Da es sich um eine {@link RuntimeException} handelt, muss sie nicht
 * zwingend in einem try-catch-Block behandelt werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.shared.messages.Message
 * @see org.sushi.client.service.ChatClientService
 */
public class NachrichtUngueltigException extends RuntimeException {

    /**
     * Konstruktor fuer eine NachrichtUngueltigException.
     *
     * @param message Die Fehlermeldung, die den Grund der Ungueltigkeit beschreibt
     */
    public NachrichtUngueltigException(String message) {
        super(message);
    }
}