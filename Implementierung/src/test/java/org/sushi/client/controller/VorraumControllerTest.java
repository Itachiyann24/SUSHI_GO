package org.sushi.client.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.server.service.LobbyService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the VorraumController class.
 * Tests login, registration, and password recovery functionality.
 */
@ExtendWith(MockitoExtension.class)
class VorraumControllerTest {

    @Mock
    private VorraumView mockView;

    @Mock
    private ClientVerbindung mockVerbindung;

    @Mock
    private LobbyService mockLobbyService;

    @Mock
    private ClientEventBus mockEventBus;

    private VorraumController controller;

    @BeforeEach
    void setUp() {
        controller = new VorraumController(mockView, mockVerbindung, mockLobbyService, mockEventBus);
    }

    // ============================================================
    // CONSTRUCTOR TESTS
    // ============================================================

    @Test
    void testConstructor() {
        assertNotNull(controller);
    }

    // ============================================================
    // LOGIN TESTS
    // ============================================================

    @Test
    void testLoginWithEmptyUsername() {
        javafx.scene.control.TextField usernameField = new javafx.scene.control.TextField();
        javafx.scene.control.PasswordField passwordField = new javafx.scene.control.PasswordField();
        passwordField.setText("password");

        when(mockView.getBenutzernameFeld()).thenReturn(usernameField);
        when(mockView.getPasswortFeld()).thenReturn(passwordField);

        // This triggers the login logic via the button action
        // We verify that the status message is set
        controller.anmelden();
        verify(mockView, atLeastOnce()).setStatusNachricht(anyString(), eq(true));
    }

    @Test
    void testLoginWithEmptyPassword() {
        javafx.scene.control.TextField usernameField = new javafx.scene.control.TextField();
        usernameField.setText("user");
        javafx.scene.control.PasswordField passwordField = new javafx.scene.control.PasswordField();

        when(mockView.getBenutzernameFeld()).thenReturn(usernameField);
        when(mockView.getPasswortFeld()).thenReturn(passwordField);

        controller.anmelden();
        verify(mockView, atLeastOnce()).setStatusNachricht(anyString(), eq(true));
    }

    @Test
    void testLoginWithValidCredentials() {
        javafx.scene.control.TextField usernameField = new javafx.scene.control.TextField();
        usernameField.setText("validUser");
        javafx.scene.control.PasswordField passwordField = new javafx.scene.control.PasswordField();
        passwordField.setText("validPassword");

        when(mockView.getBenutzernameFeld()).thenReturn(usernameField);
        when(mockView.getPasswortFeld()).thenReturn(passwordField);

        // This will attempt to make a network call
        assertDoesNotThrow(() -> controller.anmelden());
    }

    // ============================================================
    // REGISTRATION TESTS
    // ============================================================

    @Test
    void testOpenRegistrierung() {
        assertDoesNotThrow(() -> controller.openRegistrierung());
    }

    // ============================================================
    // PASSWORD RECOVERY TESTS
    // ============================================================

    @Test
    void testPasswortVergessen() {
        assertDoesNotThrow(() -> controller.passwortVergessen());
    }

    // ============================================================
    // INIT EVENTS TESTS
    // ============================================================

    @Test
    void testInitEvents() {
        // The constructor already calls initEvents()
        // We just verify the controller was created
        assertNotNull(controller);

        // Verify that buttons were configured
        verify(mockView, atLeastOnce()).getAnmeldenButton();
        verify(mockView, atLeastOnce()).getRegistrierenButton();
        verify(mockView, atLeastOnce()).getPasswortVergessenLink();
    }
}