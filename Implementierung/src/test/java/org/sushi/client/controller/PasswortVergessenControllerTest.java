package org.sushi.client.controller;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.sushi.client.gui.PasswortVergessenView;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;

import static org.mockito.Mockito.*;

class PasswortVergessenControllerTest {

    private PasswortVergessenView view;
    private ClientVerbindung verbindung;
    private VorraumView vorraumView;
    private PasswortVergessenController controller;

    private Button sendenButton;
    private Button zurueckButton;
    private TextField emailField;

    @BeforeEach
    void setup() {
        // Mock UI elements
        sendenButton = new Button();
        zurueckButton = new Button();
        emailField = new TextField();

        // Mock views
        view = mock(PasswortVergessenView.class);
        verbindung = mock(ClientVerbindung.class);
        vorraumView = mock(VorraumView.class);

        when(view.getSendenButton()).thenReturn(sendenButton);
        when(view.getZurueckButton()).thenReturn(zurueckButton);
        when(view.getEmailFeld()).thenReturn(emailField);

        controller = new PasswortVergessenController(view, verbindung, vorraumView);
    }

    @Test
    void testEmptyEmailShowsError() {
        emailField.setText("");

        sendenButton.getOnAction().handle(null);

        verify(view).setStatusNachricht("Bitte E-Mail-Adresse eingeben!", true);
    }

    @Test
    void testInvalidEmailShowsError() {
        emailField.setText("invalid-email");

        sendenButton.getOnAction().handle(null);

        verify(view).setStatusNachricht("Bitte eine gueltige E-Mail-Adresse eingeben!", true);
    }

    @Test
    void testValidEmailShowsSendingMessage() {
        emailField.setText("test@example.com");

        sendenButton.getOnAction().handle(null);

        verify(view).setStatusNachricht("Wird gesendet...", false);
    }

    @Test
    void testZurueckButtonClosesViewAndShowsVorraum() {
        zurueckButton.getOnAction().handle(null);

        verify(view).close();
        verify(vorraumView).show();
    }
}
