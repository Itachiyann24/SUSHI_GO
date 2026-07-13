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
    @DisplayName("Devrait créer un SpielerRepository avec connection null")
    void testSpielerRepository() {
        SpielerRepository repo = new SpielerRepository(null);
        assertNotNull(repo);
    }

    @Test
    @DisplayName("Devrait créer un SpielraumRepository avec connection null")
    void testSpielraumRepository() {
        SpielraumRepository repo = new SpielraumRepository(null);
        assertNotNull(repo);
    }

    @Test
    @DisplayName("Devrait créer un SpielerRaumRepository avec connection null")
    void testSpielerRaumRepository() {
        SpielerRaumRepository repo = new SpielerRaumRepository(null);
        assertNotNull(repo);
    }
}
