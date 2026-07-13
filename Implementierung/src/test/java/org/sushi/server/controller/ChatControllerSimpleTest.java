package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.service.ChatService;
import org.sushi.server.repository.ChatRepository;
import static org.junit.jupiter.api.Assertions.*;

class ChatControllerSimpleTest {

    @Test
    @DisplayName("Devrait créer une instance")
    void testConstructor() {
        ChatController controller = new ChatController(new ChatService(new ChatRepository()));
        assertNotNull(controller);
    }

    @Test
    @DisplayName("Devrait gérer un sendMessage vide")
    void testSendMessageEmpty() {
        ChatController controller = new ChatController(new ChatService(new ChatRepository()));
        String response = controller.sendMessage("");
        assertNotNull(response);
        assertTrue(response.contains("Ungueltige Chat-Nachricht"));
    }

    @Test
    @DisplayName("Devrait gérer un getLastMessage vide")
    void testGetLastMessageEmpty() {
        ChatController controller = new ChatController(new ChatService(new ChatRepository()));
        String response = controller.getLastMessage("");
        assertNotNull(response);
        assertTrue(response.contains("Keine Nachrichten vorhanden"));
    }

    @Test
    @DisplayName("Devrait gérer un getAllMessages vide")
    void testGetAllMessagesEmpty() {
        ChatController controller = new ChatController(new ChatService(new ChatRepository()));
        String response = controller.getAllMessages("");
        assertNotNull(response);
        assertEquals("[]", response);
    }
}
