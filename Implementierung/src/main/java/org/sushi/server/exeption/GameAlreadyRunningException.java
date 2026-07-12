package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn bereits ein Spiel läuft.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass ein Spieler
 * versucht, ein Spiel zu starten oder beizutreten, obwohl in diesem Raum
 * bereits ein aktives Spiel läuft. Dies kann beispielsweise der Fall sein, wenn:
 * <ul>
 *   <li>Ein Spieler versucht, ein Spiel in einem Raum zu starten, der bereits ein laufendes Spiel hat</li>
 *   <li>Ein Spieler versucht, einem Raum beizutreten, in dem bereits ein Spiel läuft</li>
 *   <li>Ein Host versucht, das Spiel erneut zu starten, während es noch läuft</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsächlich im Spiel-Service verwendet, um
 * konkurrierende Spielstarts zu verhindern.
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
 * @see org.sushi.shared.model.SpielSession
 */
public class GameAlreadyRunningException extends RuntimeException {

    /**
     * Standardkonstruktor fuer eine GameAlreadyRunningException.
     */
    public GameAlreadyRunningException() {
        super();
    }

    /**
     * Konstruktor fuer eine GameAlreadyRunningException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public GameAlreadyRunningException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine GameAlreadyRunningException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public GameAlreadyRunningException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine GameAlreadyRunningException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public GameAlreadyRunningException(Throwable cause) {
        super(cause);
    }
}