package org.sushi.server.service;

import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.messages.Message;
/**
 * Service zur Verwaltung von Chat-Nachrichten.
 * <p>
 * Der {@code ChatService} bildet die Geschäftslogik für das Speichern und
 * Abrufen von Chat-Nachrichten ab. Aktuell wird lediglich die zuletzt
 * empfangene Nachricht im {@link ChatRepository} gespeichert.
 * </p>
 *
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Entgegennahme eingehender Chat-Nachrichten</li>
 *     <li>Speichern der letzten Nachricht im Repository</li>
 *     <li>Bereitstellen der zuletzt gespeicherten Nachricht</li>
 * </ul>
 */
public class ChatService {

    /**
     * Repository, das die gespeicherten Chat-Nachrichten verwaltet.
     */
    private final ChatRepository chatRepository;
    /**
     * Erstellt einen neuen ChatService.
     *
     * @param chatRepository Repository zur Speicherung der letzten Chat-Nachricht
     */
    public ChatService(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }
    /**
     * Speichert eine eingehende Chat-Nachricht.
     * <p>
     * Die Nachricht wird als "letzte Nachricht" im {@link ChatRepository}
     * abgelegt. Eine Historie oder Persistenz wird aktuell nicht geführt.
     * </p>
     *
     * @param message die zu speichernde Chat-Nachricht
     */
    public void sendMessage(Message message){
        chatRepository.setLastMessage(message);
    }
    /**
     * Gibt die zuletzt gespeicherte Chat-Nachricht zurück.
     *
     * @return die letzte Nachricht oder {@code null}, falls keine vorhanden ist
     */
    public Message getLastMessage(){
        return chatRepository.getLastMessage();
    }
}
