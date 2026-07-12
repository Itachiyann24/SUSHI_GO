package org.sushi.server.exeption;

/**
 * Generische Exception fuer Raum-bezogene Fehler.
 * <p>
 * Diese Laufzeit-Exception dient als Basis-Exception fuer alle
 * raumbezogenen Fehler im System. Sie kann verwendet werden, um
 * verschiedene Arten von Raumfehlern zu kapseln und einheitlich
 * zu behandeln.
 * </p>
 * <p>
 * Typische Anwendungsfaelle sind:
 * <ul>
 *   <li>Ungueltige Raumoperationen</li>
 *   <li>Fehler bei der Raumverwaltung</li>
 *   <li>Inkonsistenzen im Raumzustand</li>
 *   <li>Allgemeine Raumlogik-Fehler</li>
 * </ul>
 * </p>
 * <p>
 * Diese Exception wird hauptsaechlich im Lobby-Service verwendet.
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
 * @see InvalidRoomIdException
 * @see PlayerAlreadyInRoomException
 * @see NotEnoughPlayerException
 */
public class RoomException extends RuntimeException {

    /**
     * Konstruktor fuer eine RoomException mit einer Fehlermeldung.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     */
    public RoomException(String message) {
        super(message);
    }

    /**
     * Konstruktor fuer eine RoomException mit einer Fehlermeldung
     * und einer zugrundeliegenden Ursache.
     *
     * @param message Die Fehlermeldung, die den Grund des Fehlers beschreibt
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public RoomException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Konstruktor fuer eine RoomException mit einer
     * zugrundeliegenden Ursache.
     *
     * @param cause Die zugrundeliegende Ursache der Ausnahme
     */
    public RoomException(Throwable cause) {
        super(cause);
    }
}