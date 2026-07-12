package org.sushi.server.exeption;

/**
 * Exception, die geworfen wird, wenn ein Spieler bereits in einem Raum ist.
 * <p>
 * Diese Laufzeit-Exception wird verwendet, um anzuzeigen, dass ein Spieler
 * versucht, einem Raum beizutreten oder einen Raum zu erstellen, obwohl
 * er sich bereits in einem anderen Raum befindet.
 * </p>
 * <p>
 * Typische Anwendungsfaelle sind:
 * <ul>
 *   <li>Ein Spieler versucht, einem Raum beizutreten, obwohl er bereits in einem Raum ist</li>
 *   <li>Ein Spieler versucht, einen neuen Raum zu erstellen, obwohl er bereits in einem Raum ist</li>
 *   <li>Ein Spieler versucht, einem Raum beizutreten, in dem er bereits ist</li>
 *   <li>Ein Spieler versucht, einem Raum beizutreten, der bereits voll ist</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Lobby-Service verwendet, um
 * doppelte Raumeintritte zu verhindern.
 * </p>
 * <p>
 * Da es sich um eine {@link RuntimeException} handelt, muss sie nicht
 * zwingend in einem try-catch-Block behandelt werden.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.LobbyService
 * @see org.sushi.server.controller.LobbyController
 * @see org.sushi.shared.model.SpielRaum
 */
public class PlayerAlreadyInRommException extends RuntimeException {

    /**
     * Konstruktor fuer eine PlayerAlreadyInRommException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public PlayerAlreadyInRommException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine PlayerAlreadyInRommException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public PlayerAlreadyInRommException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine PlayerAlreadyInRommException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public PlayerAlreadyInRommException(Throwable cause) {
        super(cause);
    }
}