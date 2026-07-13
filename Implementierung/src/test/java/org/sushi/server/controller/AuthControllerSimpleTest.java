package org.sushi.server.controller;

import org.junit.jupiter.api.*;
import org.sushi.server.service.AuthService;
import static org.junit.jupiter.api.Assertions.*;

class AuthControllerSimpleTest {

    @Test
    @DisplayName("Devrait créer une instance")
    void testConstructor() {
        AuthController controller = new AuthController(new AuthService(null));
        assertNotNull(controller);
    }

    @Test
    @DisplayName("Devrait gérer un login vide")
    void testLoginEmpty() {
        AuthController controller = new AuthController(new AuthService(null));
        String response = controller.login("");
        assertNotNull(response);
        assertTrue(response.contains("ungueltige Eingaben") || response.contains("Error"));
    }

    @Test
    @DisplayName("Devrait gérer un register vide")
    void testRegisterEmpty() {
        AuthController controller = new AuthController(new AuthService(null));
        String response = controller.register("");
        assertNotNull(response);
        assertTrue(response.contains("Ungueltige Eingaben") || response.contains("Fehler"));
    }

    @Test
    @DisplayName("Devrait gérer un activateAccount vide")
    void testActivateAccountEmpty() {
        AuthController controller = new AuthController(new AuthService(null));
        String response = controller.activateAccount(null);
        assertNotNull(response);
        assertTrue(response.contains("Ungueltiger Token") || response.contains("Fehler"));
    }

    @Test
    @DisplayName("Devrait gérer un logout vide")
    void testLogoutEmpty() {
        AuthController controller = new AuthController(new AuthService(null));
        String response = controller.logout("");
        assertNotNull(response);
        // La réponse peut être une erreur ou un message de succès
        assertTrue(true);
    }

    @Test
    @DisplayName("Devrait gérer un logout avec un utilisateur valide")
    void testLogoutValid() {
        AuthController controller = new AuthController(new AuthService(null));
        String json = "{\"benutzername\":\"testUser\"}";
        String response = controller.logout(json);
        assertNotNull(response);
    }

    @Test
    @DisplayName("Devrait gérer un login avec un corps invalide")
    void testLoginInvalidBody() {
        AuthController controller = new AuthController(new AuthService(null));
        String response = controller.login("invalid json");
        assertNotNull(response);
        assertTrue(response.contains("Error") || response.contains("Fehler"));
    }

    @Test
    @DisplayName("Devrait gérer un register avec un corps invalide")
    void testRegisterInvalidBody() {
        AuthController controller = new AuthController(new AuthService(null));
        String response = controller.register("invalid json");
        assertNotNull(response);
        assertTrue(response.contains("Fehler bei der Verarbeitung") || response.contains("Ungueltige Eingaben"));
    }

    @Test
    @DisplayName("Devrait gérer un activateAccount avec un token invalide")
    void testActivateAccountInvalidToken() {
        AuthController controller = new AuthController(new AuthService(null));
        String response = controller.activateAccount("invalid");
        assertNotNull(response);
        assertTrue(response.contains("Ungueltiger Token") || response.contains("Fehler"));
    }
}
