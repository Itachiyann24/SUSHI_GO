package org.sushi.client.event;

import org.sushi.shared.messages.Message;

/**
 * Schnittstelle fuer Chat-Ereignislistener.
 * <p>
 * Diese Schnittstelle definiert den Vertrag fuer Klassen, die auf
 * eingehende Chat-Nachrichten reagieren moechten. Implementierende
 * Klassen koennen sich beim Chat-Service registrieren und werden
 * bei Empfang einer neuen Nachricht benachrichtigt.
 * </p>
 * <p>
 * Typische Implementierungen sind Controller-Klassen, die Chat-Nachrichten
 * in der Benutzeroberflaeche anzeigen.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see Message
 * @see org.sushi.client.service.ChatClientService
 * @see org.sushi.client.controller.SpielController
 */
public interface ChatListener {

    /**
     * Wird aufgerufen, wenn eine neue Chat-Nachricht empfangen wurde.
     * <p>
     * Diese Methode wird vom Chat-Service aufgerufen, sobald eine
     * neue Nachricht fuer den aktuellen Raum verfuegbar ist.
     * Die Implementierung sollte die Nachricht in der Benutzeroberflaeche
     * anzeigen.
     * </p>
     *
     * @param msg Die empfangene Chat-Nachricht als {@link Message}-Objekt
     */
    void onChatMessageReceived(Message msg);
}