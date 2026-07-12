package org.sushi.server.repository;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChatRepositoryTest {
    @Test
    void testConstructor() {
        ChatRepository repo = new ChatRepository();
        assertNotNull(repo);
    }
}
