package org.sushi.server.repository;

import org.sushi.shared.messages.Message;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository fuer die Speicherung und Verwaltung von Chat-Nachrichten.
 * <p>
 * Diese Klasse speichert Chat-Nachrichten pro Raum in einer In-Memory-Map.
 * Sie bietet Methoden zum Hinzufuegen, Abrufen aller Nachrichten und
 * Abrufen der letzten Nachricht eines Raums.
 * </p>
 * <p>
 * Die Methoden sind synchronisiert, um Thread-Sicherheit bei gleichzeitigen
 * Zugriffen aus verschiedenen Client-Threads zu gewaehrleisten.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see Message
 */
public class ChatRepository {

    // roomId -> list of messages
    private final Map<String, List<Message>> messagesByRoom = new HashMap<>();

    /**
     * Fuegt eine neue Nachricht zum Repository hinzu.
     * <p>
     * Die Nachricht wird der Liste fuer den entsprechenden Raum hinzugefuegt.
     * Falls fuer den Raum noch keine Liste existiert, wird eine neue erstellt.
     * </p>
     *
     * @param msg Die hinzuzufuegende Nachricht
     */
    public synchronized void addMessage(Message msg) {
        messagesByRoom
                .computeIfAbsent(msg.getRaumName(), name -> new ArrayList<>())
                .add(msg);
    }

    /**
     * Gibt alle Nachrichten eines Raums zurueck.
     *
     * @param roomId Die ID des Raums
     * @return Eine Liste aller Nachrichten des Raums (leere Liste, falls keine vorhanden)
     */
    public synchronized List<Message> getAllMessages(String roomId) {
        return new ArrayList<>(messagesByRoom.getOrDefault(roomId, List.of()));
    }

    /**
     * Gibt die letzte Nachricht eines Raums zurueck.
     *
     * @param roomId Die ID des Raums
     * @return Die letzte Nachricht des Raums oder null, falls keine Nachrichten vorhanden sind
     */
    public synchronized Message getLastMessage(String roomId) {
        List<Message> list = messagesByRoom.get(roomId);
        if (list == null || list.isEmpty()) return null;
        return list.getLast();
    }
}