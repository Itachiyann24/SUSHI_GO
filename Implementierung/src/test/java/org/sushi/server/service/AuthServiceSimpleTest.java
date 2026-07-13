package org.sushi.server.service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceSimpleTest {

    @Test
    @DisplayName("Devrait créer une instance")
    void testConstructor() {
        AuthService authService = new AuthService(null);
        assertNotNull(authService);
    }

    @Test
    @DisplayName("Devrait gérer un logout sans erreur")
    void testLogout() {
        AuthService authService = new AuthService(null);
        assertDoesNotThrow(() -> authService.logout("testUser"));
    }
}
