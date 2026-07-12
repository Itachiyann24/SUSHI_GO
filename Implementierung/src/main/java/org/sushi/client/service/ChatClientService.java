package org.sushi.client.service;

import org.sushi.client.event.ChatListener;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Service fuer die Chat-Kommunikation zwischen Client und Server.
 * <p>
 * Diese Klasse ist verantwortlich fuer das Senden und Empfangen von
 * Chat-Nachrichten. Sie verwendet den {@link ClientVerbindung}-Client
 * fuer die HTTP-Kommunikation und informiert registrierte Listener
 * ueber neue Nachrichten.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see ChatListener
 * @see ClientVerbindung
 * @see Message
 */
public class ChatClientService {

    private final ClientVerbindung verbindung;
    private UUID lastId;
    private final String raumName;
    private ChatListener listener;

    /**
     * Setzt den Chat-Listener fuer eingehende Nachrichten.
     *
     * @param listener Der zu registrierende Listener
     */
    public void setListener(ChatListener listener) {
        this.listener = listener;
    }

    /**
     * Konstruktor fuer den ChatClientService.
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param raumName Der Name des Raums, fuer den der Chat gilt
     */
    public ChatClientService(ClientVerbindung verbindung, String raumName) {
        this.verbindung = verbindung;
        this.raumName = raumName;
    }

    /**
     * Sendet eine Chat-Nachricht an den Server.
     * <p>
     * Die Nachricht wird als JSON an den Server gesendet und die
     * letzte Nachrichten-ID wird fuer die Duplikatserkennung gespeichert.
     * </p>
     *
     * @param message Die zu sendende Nachricht
     */
    public void sendMessage(Message message) {
        verbindung.post("/chat/send", Json.toJson(message));
        this.lastId = message.getId();
    }

    /**
     * Ruft die letzte Chat-Nachricht vom Server ab.
     * <p>
     * Diese Methode fragt die letzte Nachricht fuer den Raum ab und
     * informiert den Listener, falls eine neue Nachricht empfangen wurde.
     * Duplikate werden anhand der Nachrichten-ID erkannt und ignoriert.
     * </p>
     */
    public void fetchLastMessage() {
        String url = "/chat/last?raumName=" + URLEncoder.encode(raumName, StandardCharsets.UTF_8);
        String json = verbindung.get(url);

        Message msg = Json.fromJson(json, Message.class);

        if (msg == null || msg.getSender() == null || msg.getText() == null || msg.getTimestamp() == null) {
            return;
        }

        if (msg.getId().equals(lastId)) {
            return;
        }

        if (listener != null) {
            listener.onChatMessageReceived(msg);
        }

        lastId = msg.getId();
    }
}