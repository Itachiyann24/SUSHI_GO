package org.sushi.server.repository;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class RepositorySimpleTest {

    @Test
    @DisplayName("Devrait créer un ChatRepository")
    void testChatRepository() {
        ChatRepository repo = new ChatRepository();
        assertNotNull(repo);
    }

    @Test
    @DisplayName("Devrait créer un SpielerRepository")
    void testSpielerRepository() {
        SpielerRepository repo = new SpielerRepository(null);
        assertNotNull(repo);
    }

    @Test
    @DisplayName("Devrait créer un SpielraumRepository")
    void testSpielraumRepository() {
        SpielraumRepository repo = new SpielraumRepository(null);
        assertNotNull(repo);
    }

    @Test
    @DisplayName("Devrait créer un SpielerRaumRepository")
    void testSpielerRaumRepository() {
        SpielerRaumRepository repo = new SpielerRaumRepository(null);
        assertNotNull(repo);
    }
}
