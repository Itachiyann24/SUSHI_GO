package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.ChatRepository;
import static org.junit.jupiter.api.Assertions.*;

class ChatServiceSimpleTest {

    @Test
    @DisplayName("Devrait créer une instance")
    void testConstructor() {
        ChatService chatService = new ChatService(new ChatRepository());
        assertNotNull(chatService);
    }
}
