package org.sushi.client.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.sushi.client.event.ChatListener;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class ChatClientServiceTest {

    private ClientVerbindung verbindung;
    private ChatClientService service;
    private ChatListener listener;

    @BeforeEach
    void setup() {
        // Mock für HTTP‑Verbindung
        verbindung = mock(ClientVerbindung.class);

        // Mock für Listener
        listener = mock(ChatListener.class);

        // Service initialisieren
        service = new ChatClientService(verbindung, "Raum1");
        service.setListener(listener);
    }

    @Test
    void testSendMessageSendsJson() {
        // Nachricht erstellen
        Message msg = new Message("Michel", "Salut", LocalDateTime.now(), "Raum1");

        // Methode aufrufen
        service.sendMessage(msg);

        // JSON abfangen
        ArgumentCaptor<String> jsonCaptor = ArgumentCaptor.forClass(String.class);
        verify(verbindung).post(eq("/chat/send"), jsonCaptor.capture());

        String json = jsonCaptor.getValue();

        // Überprüfen ob JSON korrekt ist
        assertTrue(json.contains("\"sender\":\"Michel\""));
        assertTrue(json.contains("\"text\":\"Salut\""));
    }

    @Test
    void testFetchLastMessageIgnoresNullMessage() {
        // Server gibt "null" zurück → Json.fromJson liefert null
        when(verbindung.get(anyString())).thenReturn("null");

        service.fetchLastMessage();

        // Listener darf NICHT aufgerufen werden
        verify(listener, never()).onChatMessageReceived(any());
    }

    @Test
    void testFetchLastMessageIgnoresIncompleteMessage() {
        // Nachricht ohne Pflichtfelder → wird ignoriert
        String json = "{\"id\":\"" + UUID.randomUUID() + "\"}";
        when(verbindung.get(anyString())).thenReturn(json);

        service.fetchLastMessage();

        verify(listener, never()).onChatMessageReceived(any());
    }

    @Test
    void testFetchLastMessageIgnoresDuplicateMessage() {
        // Eine Nachricht erzeugen
        Message msg = new Message("Michel", "Salut", LocalDateTime.now(), "Raum1");

        // lastId simulieren → indem wir sendMessage aufrufen
        service.sendMessage(msg);

        // JSON der gleichen Nachricht zurückgeben
        when(verbindung.get(anyString())).thenReturn(Json.toJson(msg));

        // fetchLastMessage aufrufen
        service.fetchLastMessage();

        // Listener DARF NICHT aufgerufen werden, weil es ein Duplikat ist
        verify(listener, never()).onChatMessageReceived(any());
    }

    @Test
    void testFetchLastMessageCallsListenerForNewMessage() {
        // Neue Nachricht erzeugen
        Message msg = new Message("Michel", "Salut", LocalDateTime.now(), "Raum1");

        // JSON zurückgeben
        when(verbindung.get(anyString())).thenReturn(Json.toJson(msg));

        // fetchLastMessage aufrufen
        service.fetchLastMessage();

        // Listener MUSS aufgerufen werden
        verify(listener).onChatMessageReceived(any(Message.class));
    }

    @Test
    void testFetchLastMessageWithoutListenerDoesNotCrash() {
        // Listener entfernen
        service.setListener(null);

        Message msg = new Message("Michel", "Salut", LocalDateTime.now(), "Raum1");
        when(verbindung.get(anyString())).thenReturn(Json.toJson(msg));

        // Darf NICHT abstürzen
        service.fetchLastMessage();
    }
}
