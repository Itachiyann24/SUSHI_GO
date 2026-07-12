package org.sushi.shared.dto;

/**
 * DTO fuer Chat-Nachrichten.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um Chat-Nachrichten
 * zwischen Client und Server zu uebertragen. Es enthaelt den Absender,
 * den Nachrichtentext und den Zeitstempel der Nachricht.
 * </p>
 *
 * @param sender Der Absender der Nachricht (Benutzername)
 * @param text Der Inhalt der Nachricht
 * @param timestamp Der Zeitstempel der Nachricht (Unix-Timestamp in Millisekunden)
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.shared.messages.Message
 * @see org.sushi.server.service.ChatService
 */
public record ChatNachrichtDTO(String sender, String text, long timestamp) {
}