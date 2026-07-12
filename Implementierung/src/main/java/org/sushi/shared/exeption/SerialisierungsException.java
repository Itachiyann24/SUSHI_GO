package org.sushi.shared.exeption;

/**
 * Exception, die geworfen wird, wenn ein Serialisierungs- oder Deserialisierungsfehler auftritt.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass die Konvertierung
 * eines Objekts in JSON (Serialisierung) oder von JSON in ein Objekt
 * (Deserialisierung) fehlgeschlagen ist. Dies kann verschiedene Ursachen haben,
 * wie zum Beispiel:
 * <ul>
 *   <li>Ungueltiges JSON-Format</li>
 *   <li>Fehlende oder falsche Felder im JSON</li>
 *   <li>Typkonvertierungsfehler</li>
 *   <li>Zirkulaere Referenzen</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich in der {@link org.sushi.util.Json}-Klasse
 * verwendet, um Serialisierungsfehler zu kapseln.
 * </p>
 * <p>
 * Da es sich um eine {@link RuntimeException} handelt, muss sie nicht
 * zwingend in einem try-catch-Block behandelt werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.util.Json
 */
public class SerialisierungsException extends RuntimeException {

    /**
     * Konstruktor fuer eine SerialisierungsException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param e Die zugrundeliegende Ursache der Ausnahme
     */
    public SerialisierungsException(String message, Exception e) {
        super(message, e);
    }

    /**
     * Konstruktor fuer eine SerialisierungsException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public SerialisierungsException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine SerialisierungsException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public SerialisierungsException(Throwable cause) {
        super(cause);
    }
}