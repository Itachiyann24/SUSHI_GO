package org.sushi.server.service;

import org.junit.jupiter.api.*;
import org.sushi.server.repository.SpielraumRepository;
import org.sushi.server.repository.SpielerRepository;
import org.sushi.server.repository.SpielerRaumRepository;
import static org.junit.jupiter.api.Assertions.*;

class LobbyServiceSimpleTest {

    private LobbyService lobbyService;

    @BeforeEach
    void setUp() {
        lobbyService = new LobbyService(
            new SpielraumRepository(null),
            new SpielerRepository(null),
            new SpielerRaumRepository(null)
        );
    }

    @Test
    @DisplayName("Devrait créer une instance")
    void testConstructor() {
        assertNotNull(lobbyService);
    }

    @Test
    @DisplayName("Devrait retourner un SpielService")
    void testGetSpielService() {
        assertNotNull(lobbyService.getSpielService());
    }
}
