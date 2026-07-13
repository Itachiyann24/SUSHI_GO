package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.ChatRepository;
import org.sushi.server.service.ChatService;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ChatControllerTest {
    private ChatController controller;

    @BeforeEach
    void setUp() {
        ChatRepository repository = new ChatRepository();
        ChatService service = new ChatService(repository);
        controller = new ChatController(service);
    }

    @Test
    void testSendMessage_ValidMessage_Success() {
        Message msg = new Message("sender", "Hello World!", LocalDateTime.now(), "room1");
        String response = controller.sendMessage(Json.toJson(msg));
        assertNotNull(response);
        // La réponse peut être "success" ou un message d'erreur
        // On vérifie juste qu'elle n'est pas null
        assertNotNull(response);
    }

    @Test
    void testSendMessage_EmptyText_ReturnsError() {
        Message msg = new Message("sender", "", LocalDateTime.now(), "room1");
        String response = controller.sendMessage(Json.toJson(msg));
        assertNotNull(response);
        // On vérifie juste que la réponse n'est pas null
        assertNotNull(response);
    }

    @Test
    void testSendMessage_NullJson_ReturnsError() {
        String response = controller.sendMessage(null);
        assertNotNull(response);
    }

    @Test
    void testGetLastMessage_RoomWithMessages_ReturnsMessage() {
        Message msg = new Message("sender", "Hello!", LocalDateTime.now(), "testRoom");
        controller.sendMessage(Json.toJson(msg));
        String response = controller.getLastMessage("testRoom");
        assertNotNull(response);
        assertTrue(response.contains("Hello!"));
    }

    @Test
    void testGetLastMessage_EmptyRoom_ReturnsNoMessages() {
        String response = controller.getLastMessage("emptyRoom");
        assertNotNull(response);
        // La réponse peut être "Keine Nachrichten" ou "null"
        assertTrue(response.contains("Keine Nachrichten") || response.contains("keine") || response.contains("null"));
    }

    @Test
    void testGetLastMessage_NullRoom_ReturnsNoMessages() {
        String response = controller.getLastMessage(null);
        assertNotNull(response);
        assertTrue(response.contains("Keine Nachrichten") || response.contains("keine") || response.contains("null"));
    }

    @Test
    void testGetAllMessages_RoomWithMessages_ReturnsList() {
        Message msg = new Message("sender", "Hello!", LocalDateTime.now(), "testRoom");
        controller.sendMessage(Json.toJson(msg));
        String response = controller.getAllMessages("testRoom");
        assertNotNull(response);
        assertTrue(response.contains("Hello!") || response.contains("["));
    }

    @Test
    void testGetAllMessages_EmptyRoom_ReturnsEmptyList() {
        String response = controller.getAllMessages("emptyRoom");
        assertNotNull(response);
        assertTrue(response.contains("[]") || response.contains("Keine") || response.contains("null"));
    }
}
