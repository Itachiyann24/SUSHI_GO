package org.sushi.client.event;

import java.time.LocalDateTime;

/**
 * Ereignis, das ausgeloest wird, wenn eine neue Chat-Nachricht empfangen wurde.
 * <p>
 * Dieses Ereignis wird ueber den {@link ClientEventBus} verteilt, um
 * Komponenten der Anwendung ueber eingehende Chat-Nachrichten zu informieren.
 * Es enthaelt alle relevanten Informationen der Nachricht.
 * </p>
 * <p>
 * Typische Empfaenger sind Controller-Klassen, die die Nachricht in der
 * Benutzeroberflaeche anzeigen.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see ClientEventBus
 * @see org.sushi.shared.messages.Message
 * @see org.sushi.client.controller.SpielRaumController
 */
public class ChatMessageReceivedEvent {

    private final String sender;
    private final String text;
    private final String timestamp;
    private final String roomId;

    /**
     * Konstruktor fuer ein ChatMessageReceivedEvent.
     *
     * @param sender Der Absender der Nachricht
     * @param text Der Inhalt der Nachricht
     * @param timestamp Der Zeitstempel der Nachricht (als ISO-formatierter String)
     * @param roomId Die ID des Raums, in dem die Nachricht gesendet wurde
     */
    public ChatMessageReceivedEvent(String sender, String text, String timestamp, String roomId) {
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp;
        this.roomId = roomId;
    }

    /**
     * Gibt den Absender der Nachricht zurueck.
     *
     * @return Der Benutzername des Absenders
     */
    public String getSender() {
        return sender;
    }

    /**
     * Gibt den Inhalt der Nachricht zurueck.
     *
     * @return Der Nachrichtentext
     */
    public String getText() {
        return text;
    }

    /**
     * Gibt den Zeitstempel der Nachricht zurueck.
     *
     * @return Der Zeitstempel als String (ISO-Format)
     */
    public String getTimestamp() {
        return timestamp;
    }

    /**
     * Gibt die ID des Raums zurueck, in dem die Nachricht gesendet wurde.
     *
     * @return Die Raum-ID
     */
    public String getRoomId() {
        return roomId;
    }
}