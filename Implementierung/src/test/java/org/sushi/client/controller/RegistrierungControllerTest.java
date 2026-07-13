package org.sushi.client.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sushi.client.gui.RegistrierungView;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the RegistrierungController class.
 * Tests user registration functionality including validation and server communication.
 */
@ExtendWith(MockitoExtension.class)
class RegistrierungControllerTest {

    @Mock
    private ClientVerbindung mockVerbindung;

    @Mock
    private VorraumView mockVorraumView;

    @Mock
    private RegistrierungView mockView;

    private RegistrierungController controller;

    @BeforeEach
    void setUp() {
        controller = new RegistrierungController(mockVerbindung, mockVorraumView);
        controller.setView(mockView);
    }

    // ============================================================
    // CONSTRUCTOR TESTS
    // ============================================================

    @Test
    void testConstructor() {
        assertNotNull(controller);
    }

    @Test
    void testSetView() {
        RegistrierungView newView = mock(RegistrierungView.class);
        controller.setView(newView);
        assertNotNull(controller);
    }

    // ============================================================
    // REGISTRATION TESTS
    // ============================================================

    @Test
    void testRegistrierenWithEmptyFields() {
        when(mockView.getBenutzernameFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getPasswortFeld()).thenReturn(new javafx.scene.control.PasswordField());
        when(mockView.getPasswortWiederholenFeld()).thenReturn(new javafx.scene.control.PasswordField());
        when(mockView.getVorNameFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getNachNameFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getEmailFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getSelectedAvatarPath()).thenReturn(null);

        // All fields are empty, should show error
        controller.registrieren();
        verify(mockView, atLeastOnce()).setStatusNachricht(anyString(), eq(true));
    }

    @Test
    void testRegistrierenWithShortUsername() {
        javafx.scene.control.TextField usernameField = new javafx.scene.control.TextField();
        usernameField.setText("ab");

        when(mockView.getBenutzernameFeld()).thenReturn(usernameField);
        when(mockView.getPasswortFeld()).thenReturn(new javafx.scene.control.PasswordField());
        when(mockView.getPasswortWiederholenFeld()).thenReturn(new javafx.scene.control.PasswordField());
        when(mockView.getVorNameFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getNachNameFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getEmailFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getSelectedAvatarPath()).thenReturn(null);

        controller.registrieren();
        verify(mockView, atLeastOnce()).setStatusNachricht(anyString(), eq(true));
    }

    @Test
    void testRegistrierenWithShortPassword() {
        javafx.scene.control.TextField usernameField = new javafx.scene.control.TextField();
        usernameField.setText("validUser");
        javafx.scene.control.PasswordField passwordField = new javafx.scene.control.PasswordField();
        passwordField.setText("123");

        when(mockView.getBenutzernameFeld()).thenReturn(usernameField);
        when(mockView.getPasswortFeld()).thenReturn(passwordField);
        when(mockView.getPasswortWiederholenFeld()).thenReturn(new javafx.scene.control.PasswordField());
        when(mockView.getVorNameFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getNachNameFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getEmailFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getSelectedAvatarPath()).thenReturn(null);

        controller.registrieren();
        verify(mockView, atLeastOnce()).setStatusNachricht(anyString(), eq(true));
    }

    @Test
    void testRegistrierenWithMismatchedPasswords() {
        javafx.scene.control.TextField usernameField = new javafx.scene.control.TextField();
        usernameField.setText("validUser");
        javafx.scene.control.PasswordField passwordField = new javafx.scene.control.PasswordField();
        passwordField.setText("password123");
        javafx.scene.control.PasswordField repeatField = new javafx.scene.control.PasswordField();
        repeatField.setText("password456");

        when(mockView.getBenutzernameFeld()).thenReturn(usernameField);
        when(mockView.getPasswortFeld()).thenReturn(passwordField);
        when(mockView.getPasswortWiederholenFeld()).thenReturn(repeatField);
        when(mockView.getVorNameFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getNachNameFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getEmailFeld()).thenReturn(new javafx.scene.control.TextField());
        when(mockView.getSelectedAvatarPath()).thenReturn(null);

        controller.registrieren();
        verify(mockView, atLeastOnce()).setStatusNachricht(anyString(), eq(true));
    }

    @Test
    void testZurueck() {
        controller.zurueck();
        verify(mockView, times(1)).close();
        verify(mockVorraumView, times(1)).show();
    }

    @Test
    void testZurueckWithNullView() {
        controller.setView(null);
        assertDoesNotThrow(() -> controller.zurueck());
    }

    @Test
    void testZurueckWithNullVorraumView() {
        RegistrierungController ctrl = new RegistrierungController(mockVerbindung, null);
        ctrl.setView(mockView);
        assertDoesNotThrow(() -> ctrl.zurueck());
        verify(mockView, times(1)).close();
    }
}