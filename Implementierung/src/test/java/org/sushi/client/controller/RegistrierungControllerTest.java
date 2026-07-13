package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sushi.client.gui.RegistrierungView;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.util.Json;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RegistrierungControllerTest {

    @Mock private ClientVerbindung verbindung;
    @Mock private VorraumView vorraumView;
    @Mock private RegistrierungView view;

    private RegistrierungController controller;

    // Champs UI simulés pour éviter les NullPointerException du controlleur
    private TextField benutzernameFeld;
    private PasswordField passwortFeld;
    private PasswordField passwortWiederholenFeld;
    private TextField vorNameFeld;
    private TextField nachNameFeld;
    private TextField emailFeld;
    private Button registrierenButton;

    @BeforeAll
    public static void initJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
            latch.await(5, TimeUnit.SECONDS);
        } catch (IllegalStateException e) {
            // Déjà initialisé
        }
    }

    @BeforeEach
    public void setUp() {
        controller = new RegistrierungController(verbindung, vorraumView);

        // Initialisation des mocks d'UI JavaFX requis par le controlleur
        benutzernameFeld = new TextField();
        passwortFeld = new PasswordField();
        passwortWiederholenFeld = new PasswordField();
        vorNameFeld = new TextField();
        nachNameFeld = new TextField();
        emailFeld = new TextField();
        registrierenButton = new Button();

        lenient().when(view.getBenutzernameFeld()).thenReturn(benutzernameFeld);
        lenient().when(view.getPasswortFeld()).thenReturn(passwortFeld);
        lenient().when(view.getPasswortWiederholenFeld()).thenReturn(passwortWiederholenFeld);
        lenient().when(view.getVorNameFeld()).thenReturn(vorNameFeld);
        lenient().when(view.getNachNameFeld()).thenReturn(nachNameFeld);
        lenient().when(view.getEmailFeld()).thenReturn(emailFeld);
        lenient().when(view.getRegistrierenButton()).thenReturn(registrierenButton);
        lenient().when(view.getSelectedAvatarPath()).thenReturn("avatar.png");

        controller.setView(view);
    }

    private void fillFields(String user, String pw, String pwRepeat, String vor, String nach, String email) {
        benutzernameFeld.setText(user);
        passwortFeld.setText(pw);
        passwortWiederholenFeld.setText(pwRepeat);
        vorNameFeld.setText(vor);
        nachNameFeld.setText(nach);
        emailFeld.setText(email);
    }

    private void waitForPlatformRunLater() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(latch::countDown);
        latch.await(2, TimeUnit.SECONDS);
    }

    // ============================================================
    // TESTS DE VALIDATION DES ENTRÉES (RÉSULTATS DIRECTS)
    // ============================================================

    @Test
    public void testRegistrieren_MissingFields() {
        fillFields("", "", "", "", "", ""); // Champs vides
        controller.registrieren();
        verify(view).setStatusNachricht("Bitte alle Felder ausfuellen!", true);
    }

    @Test
    public void testRegistrieren_UsernameTooShort() {
        fillFields("ab", "1234", "1234", "John", "Doe", "john@doe.com");
        controller.registrieren();
        verify(view).setStatusNachricht("Benutzername muss mindestens 3 Zeichen haben!", true);
    }

    @Test
    public void testRegistrieren_PasswordTooShort() {
        fillFields("user", "123", "123", "John", "Doe", "john@doe.com");
        controller.registrieren();
        verify(view).setStatusNachricht("Passwort muss mindestens 4 Zeichen haben!", true);
    }

    @Test
    public void testRegistrieren_PasswordsDoNotMatch() {
        fillFields("user", "1234", "12345", "John", "Doe", "john@doe.com");
        controller.registrieren();
        verify(view).setStatusNachricht("Passwoerter stimmen nicht ueberein!", true);
    }

    // ============================================================
    // TESTS RÉSEAU ET TRAITEMENT ASYNCHRONE
    // ============================================================

    @Test
    public void testRegistrieren_ConnectionError() throws Exception {
        fillFields("user", "1234", "1234", "John", "Doe", "john@doe.com");
        when(verbindung.post(eq("/auth/register"), anyString())).thenThrow(new RuntimeException("Server Offline"));

        controller.registrieren();

        // On attend que le thread asynchrone se lance et invoque le Platform.runLater()
        Thread.sleep(200);
        waitForPlatformRunLater();

        verify(view).setStatusNachricht("Verbindungsfehler: Server Offline", true);
        Assertions.assertFalse(registrierenButton.isDisable());
    }

    @Test
    public void testRegistrieren_ServerReturnsErrorResponse() throws Exception {
        fillFields("user", "1234", "1234", "John", "Doe", "john@doe.com");

        ErrorResponse errorObj = new ErrorResponse("Benutzername bereits vergeben!", false);
        when(verbindung.post(eq("/auth/register"), anyString())).thenReturn(Json.toJson(errorObj));

        controller.registrieren();

        Thread.sleep(200);
        waitForPlatformRunLater();

        verify(view).setStatusNachricht("Benutzername bereits vergeben!", true);
        Assertions.assertFalse(registrierenButton.isDisable());
    }

    @Test
    public void testRegistrieren_SuccessTransition() throws Exception {
        fillFields("user", "1234", "1234", "John", "Doe", "john@doe.com");

        SpielerDTO mockSpieler = new SpielerDTO("user", SpielerStatus.ONLINE);
        when(verbindung.post(eq("/auth/register"), anyString())).thenReturn(Json.toJson(mockSpieler));

        controller.registrieren();

        Thread.sleep(200);
        waitForPlatformRunLater();

        verify(view).setStatusNachricht("Registrierung erfolgreich! Du wirst zum Login weitergeleitet...", false);

        // Attendre la fin du Thread.sleep(1500) à l'intérieur du controlleur pour le changement de vue
        Thread.sleep(1600);
        waitForPlatformRunLater();

        verify(view).close();
        verify(vorraumView).show();
        verify(vorraumView).setStatusNachricht("Konto erfolgreich erstellt! Bitte anmelden.", false);
        verify(vorraumView).clearFields();
    }

    @Test
    public void testRegistrieren_ParsingOrUnknownError() throws Exception {
        fillFields("user", "1234", "1234", "John", "Doe", "john@doe.com");
        // Réponse serveur tronquée / invalide
        when(verbindung.post(eq("/auth/register"), anyString())).thenReturn("{ invalid json }");

        controller.registrieren();

        Thread.sleep(200);
        waitForPlatformRunLater();

        verify(view).setStatusNachricht(contains("Fehler beim Verarbeiten der Server-Antwort"), eq(true));
    }

    // ============================================================
    // NAVIGATION
    // ============================================================

    @Test
    public void testZurueck() {
        controller.zurueck();
        verify(view).close();
        verify(vorraumView).show();
    }
}