package org.sushi.server.service;

import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.messages.Message;

import java.util.List;

/**
 * Service fuer die Chat-Kommunikation auf dem Server.
 * <p>
 * Diese Klasse ist verantwortlich fuer die Verarbeitung von Chat-Nachrichten.
 * Sie delegiert die Speicherung und den Abruf von Nachrichten an das
 * {@link ChatRepository}.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *   <li>Senden von Chat-Nachrichten (Speicherung im Repository)</li>
 *   <li>Abrufen aller Nachrichten eines Raums</li>
 *   <li>Abrufen der letzten Nachricht eines Raums</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see ChatRepository
 * @see Message
 */
public class ChatService {

    private final ChatRepository repo;

    /**
     * Konstruktor fuer den ChatService.
     *
     * @param repo Das ChatRepository fuer die Speicherung von Nachrichten
     */
    public ChatService(ChatRepository repo) {
        this.repo = repo;
    }

    /**
     * Sendet eine Chat-Nachricht.
     * <p>
     * Die Nachricht wird im Repository gespeichert und ist damit fuer
     * andere Spieler im selben Raum abrufbar.
     * </p>
     *
     * @param msg Die zu sendende Nachricht
     */
    public void sendMessage(Message msg) {
        repo.addMessage(msg);
    }

    /**
     * Gibt alle Chat-Nachrichten eines Raums zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Liste aller Nachrichten des Raums
     */
    public List<Message> getAllMessages(String raumName) {
        return repo.getAllMessages(raumName);
    }

    /**
     * Gibt die letzte Chat-Nachricht eines Raums zurueck.
     *
     * @param raumName Der Name des Raums
     * @return Die letzte Nachricht des Raums oder null, falls keine vorhanden
     */
    public Message getLastMessage(String raumName) {
        return repo.getLastMessage(raumName);
    }
}