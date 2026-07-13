package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.ChatRepository;
import org.sushi.shared.messages.Message;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ChatServiceTest {

    private ChatService chatService;
    private ChatRepository repository;

    @BeforeEach
    void setUp() {
        repository = new ChatRepository();
        chatService = new ChatService(repository);
    }

    @Test
    @DisplayName("Devrait envoyer un message")
    void testSendMessage() {
        Message msg = new Message("Sender", "Hello", LocalDateTime.now(), "room1");
        chatService.sendMessage(msg);
        List<Message> messages = chatService.getAllMessages("room1");
        assertEquals(1, messages.size());
        assertEquals("Hello", messages.get(0).getText());
    }

    @Test
    @DisplayName("Devrait récupérer tous les messages d'un room")
    void testGetAllMessages() {
        Message msg1 = new Message("Sender1", "Hello", LocalDateTime.now(), "room1");
        Message msg2 = new Message("Sender2", "World", LocalDateTime.now(), "room1");
        chatService.sendMessage(msg1);
        chatService.sendMessage(msg2);
        List<Message> messages = chatService.getAllMessages("room1");
        assertEquals(2, messages.size());
    }

    @Test
    @DisplayName("Devrait récupérer le dernier message")
    void testGetLastMessage() {
        Message msg1 = new Message("Sender1", "First", LocalDateTime.now(), "room1");
        Message msg2 = new Message("Sender2", "Last", LocalDateTime.now(), "room1");
        chatService.sendMessage(msg1);
        chatService.sendMessage(msg2);
        Message last = chatService.getLastMessage("room1");
        assertNotNull(last);
        assertEquals("Last", last.getText());
    }

    @Test
    @DisplayName("Devrait retourner null pour un room vide")
    void testGetLastMessage_EmptyRoom() {
        Message last = chatService.getLastMessage("Inexistant");
        assertNull(last);
    }

    @Test
    @DisplayName("Devrait gérer des messages dans différents rooms")
    void testMessagesInDifferentRooms() {
        Message msg1 = new Message("Sender1", "Hello", LocalDateTime.now(), "room1");
        Message msg2 = new Message("Sender2", "World", LocalDateTime.now(), "room2");
        chatService.sendMessage(msg1);
        chatService.sendMessage(msg2);
        assertEquals(1, chatService.getAllMessages("room1").size());
        assertEquals(1, chatService.getAllMessages("room2").size());
    }
}
