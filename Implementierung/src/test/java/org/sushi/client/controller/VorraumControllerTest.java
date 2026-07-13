package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.server.service.LobbyService;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class VorraumControllerTest {

    private VorraumView viewMock;
    private ClientVerbindung verbindungMock;
    private LobbyService lobbyServiceMock;
    private ClientEventBus eventBusMock;

    private Button anmeldenButton;
    private Button registrierenButton;
    private Hyperlink passwortVergessenLink;
    private TextField benutzernameFeld;
    private PasswordField passwortFeld;

    private VorraumController controller;

    @BeforeAll
    static void initJavaFX() throws InterruptedException {
        // Solutionner le problème d'incompatibilité de Byte Buddy (utilisé par Mockito) avec Java 21+ / Java 23
        System.setProperty("net.bytebuddy.experimental", "true");

        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
            latch.await(5, TimeUnit.SECONDS);
        } catch (IllegalStateException e) {
            // Si le toolkit est déjà démarré par une autre classe de test, on ignore l'exception
            if (e.getMessage().contains("Toolkit already initialized")) {
                latch.countDown();
            } else {
                throw e;
            }
        }
    }

    @BeforeEach
    void setUp() throws InterruptedException {
        viewMock = mock(VorraumView.class);
        verbindungMock = mock(ClientVerbindung.class);
        lobbyServiceMock = mock(LobbyService.class);
        eventBusMock = mock(ClientEventBus.class);

        // Instanciation des composants JavaFX sur leur thread dédié
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(() -> {
            anmeldenButton = new Button();
            registrierenButton = new Button();
            passwortVergessenLink = new Hyperlink();
            benutzernameFeld = new TextField();
            passwortFeld = new PasswordField();

            // Attacher les nœuds à une scène et une structure de fenêtre (Stage) active
            // Évite d'obtenir des NullPointerException sur getScene().getWindow() lors de l'exécution
            Stage stage = new Stage();
            Scene scene = new Scene(benutzernameFeld);
            stage.setScene(scene);

            latch.countDown();
        });

        assertTrue(latch.await(3, TimeUnit.SECONDS), "L'initialisation des composants JavaFX a expiré.");

        // Configuration des stubs de retour de la vue fictive (Mock)
        when(viewMock.getAnmeldenButton()).thenReturn(anmeldenButton);
        when(viewMock.getRegistrierenButton()).thenReturn(registrierenButton);
        when(viewMock.getPasswortVergessenLink()).thenReturn(passwortVergessenLink);
        when(viewMock.getBenutzernameFeld()).thenReturn(benutzernameFeld);
        when(viewMock.getPasswortFeld()).thenReturn(passwortFeld);

        // Initialisation du contrôleur cible
        controller = new VorraumController(viewMock, verbindungMock, lobbyServiceMock, eventBusMock);
    }

    @Test
    void testAnmelden_ChampsVides() {
        benutzernameFeld.setText("");
        passwortFeld.setText("");

        controller.anmelden();

        verify(viewMock).setStatusNachricht("Bitte Benutzername und Passwort eingeben!", true);
        verifyNoInteractions(verbindungMock);
    }

    @Test
    void testAnmelden_Succes() throws Exception {
        benutzernameFeld.setText("Pascal");
        passwortFeld.setText("password123");

        String mockResponse = "{\"benutzername\":\"Pascal\",\"id\":123}";
        when(verbindungMock.post(eq("/auth/login"), anyString())).thenReturn(mockResponse);

        CountDownLatch latch = new CountDownLatch(1);

        doAnswer(invocation -> {
            String message = invocation.getArgument(0);
            if (message != null && message.contains("Login erfolgreich!")) {
                latch.countDown();
            }
            return null;
        }).when(viewMock).setStatusNachricht(anyString(), anyBoolean());

        Platform.runLater(() -> anmeldenButton.fire());

        boolean finished = latch.await(3, TimeUnit.SECONDS);
        assertTrue(finished, "Le thread réseau asynchrone a expiré (timeout).");

        verify(viewMock).setStatusNachricht("Anmeldung wird verarbeitet...", false);
        verify(verbindungMock).post(eq("/auth/login"), contains("Pascal"));
        verify(viewMock).setStatusNachricht("Login erfolgreich! Willkommen Pascal!", false);
    }

    @Test
    void testAnmelden_ErreurIdentifiants() throws Exception {
        benutzernameFeld.setText("MauvaisUser");
        passwortFeld.setText("FauxMdp");

        String mockErrorResponse = "{\"message\":\"Passwort ungültig\"}";
        when(verbindungMock.post(eq("/auth/login"), anyString())).thenReturn(mockErrorResponse);

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(viewMock).setStatusNachricht("Passwort ungültig", true);

        Platform.runLater(() -> anmeldenButton.fire());

        assertTrue(latch.await(3, TimeUnit.SECONDS), "Le thread réseau n'a pas répondu à temps.");
        verify(viewMock).setStatusNachricht("Passwort ungültig", true);
    }

    @Test
    void testAnmelden_ErreurReseau() throws Exception {
        benutzernameFeld.setText("User");
        passwortFeld.setText("Mdp");

        when(verbindungMock.post(anyString(), anyString())).thenThrow(new RuntimeException("Connexion perdue"));

        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(viewMock).setStatusNachricht(contains("Verbindungsfehler:"), eq(true));

        Platform.runLater(() -> anmeldenButton.fire());

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        verify(viewMock).setStatusNachricht("Verbindungsfehler: Connexion perdue", true);
    }
}