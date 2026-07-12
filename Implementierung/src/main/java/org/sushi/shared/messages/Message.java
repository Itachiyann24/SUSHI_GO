package org.sushi.shared.messages;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Repraesentiert eine Chat-Nachricht im Sushi Go!-System.
 * <p>
 * Diese Klasse kapselt alle Informationen einer Chat-Nachricht,
 * einschliesslich Absender, Inhalt, Zeitstempel und Raum-Zugehoerigkeit.
 * Sie wird fuer die Kommunikation zwischen Client und Server verwendet.
 * </p>
 * <p>
 * Die Klasse enthaelt einen parameterlosen Konstruktor fuer die
 * JSON-Deserialisierung und Getter/Setter fuer alle Felder.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.server.service.ChatService
 * @see org.sushi.client.service.ChatClientService
 */
public class Message {

    private UUID id;
    private String sender;
    private String text;
    private String timestamp;
    private String raumName;

    /**
     * Standardkonstruktor fuer die JSON-Deserialisierung.
     * <p>
     * Dieser Konstruktor ist erforderlich, damit JSON-Bibliotheken
     * Objekte dieser Klasse erstellen koennen.
     * </p>
     */
    public Message() {
    }

    /**
     * Konstruktor fuer eine neue Nachricht.
     * <p>
     * Generiert automatisch eine eindeutige ID fuer die Nachricht.
     * </p>
     *
     * @param sender Der Absender der Nachricht
     * @param text Der Inhalt der Nachricht
     * @param timestamp Der Zeitstempel der Nachricht
     * @param raumName Der Name des Raums, in dem die Nachricht gesendet wurde
     */
    public Message(String sender, String text, LocalDateTime timestamp, String raumName) {
        this.id = UUID.randomUUID();
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp.toString();
        this.raumName = raumName;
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
     * Setzt den Absender der Nachricht.
     *
     * @param sender Der Benutzername des Absenders
     */
    public void setSender(String sender) {
        this.sender = sender;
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
     * Setzt den Inhalt der Nachricht.
     *
     * @param text Der Nachrichtentext
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * Gibt den Zeitstempel der Nachricht zurueck.
     *
     * @return Der Zeitstempel als String
     */
    public String getTimestamp() {
        return timestamp;
    }

    /**
     * Setzt den Zeitstempel der Nachricht.
     *
     * @param timestamp Der Zeitstempel als String
     */
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gibt den Namen des Raums zurueck, in dem die Nachricht gesendet wurde.
     *
     * @return Der Raumname
     */
    public String getRaumName() {
        return raumName;
    }

    /**
     * Setzt den Namen des Raums, in dem die Nachricht gesendet wurde.
     *
     * @param raumName Der Raumname
     */
    public void setRaumName(String raumName) {
        this.raumName = raumName;
    }

    /**
     * Gibt die eindeutige ID der Nachricht zurueck.
     *
     * @return Die UUID der Nachricht
     */
    public UUID getId() {
        return id;
    }

    /**
     * Setzt die eindeutige ID der Nachricht.
     *
     * @param id Die UUID der Nachricht
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Gibt eine formatierte String-Repraesentation der Nachricht zurueck.
     * <p>
     * Das Format ist: "[HH:mm:ss] \nAbsender: \nText"
     * </p>
     *
     * @return Die formatierte Nachricht als String
     */
    @Override
    public String toString() {
        String time = LocalDateTime.parse(timestamp).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        return "[" + time + "] \n" + sender + ": \n" + text;
    }
}