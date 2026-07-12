package org.sushi.client.controller;

import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.PasswortVergessenView;
import org.sushi.client.gui.RegistrierungView;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.LoginDTO;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.util.Json;

import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * Controller fuer den Vorraum (Login/Registrierungs-Bereich).
 * <p>
 * Diese Klasse ist verantwortlich fuer die Verarbeitung von Benutzerinteraktionen
 * im Login- und Registrierungsbereich. Sie validiert Benutzereingaben
 * client-seitig und kommuniziert mit dem Server ueber HTTP-Requests.
 * </p>
 * <p>
 * Zu den Aufgaben gehoeren:
 * <ul>
 *   <li>Verarbeitung von Login-Anfragen</li>
 *   <li>Weiterleitung zur Registrierungsansicht</li>
 *   <li>Weiterleitung zur Passwort-Vergessen-Funktion</li>
 *   <li>Oeffnen der Lobby nach erfolgreichem Login</li>
 * </ul>
 * </p>
 *
 * @author Pascal Nague
 * @version 1.0
 * @see VorraumView
 * @see ClientVerbindung
 * @see LobbyController
 * @see RegistrierungController
 */
public class VorraumController {

    /** Die zugehoerige View fuer den Vorraum */
    private final VorraumView view;

    /** Die HTTP-Verbindung zum Server */
    private final ClientVerbindung verbindung;

    /** Der LobbyService fuer die Verwaltung der Lobby */
    private final LobbyService lobbyService;

    /** Der Event-Bus fuer die Ereigniskommunikation */
    private final ClientEventBus eventBus;

    /**
     * Konstruktor fuer den VorraumController.
     *
     * @param view Die zugehoerige View
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param lobbyService Der LobbyService fuer die Verwaltung der Lobby
     * @param eventBus Der Event-Bus fuer die Ereigniskommunikation
     */
    public VorraumController(VorraumView view, ClientVerbindung verbindung, LobbyService lobbyService, ClientEventBus eventBus) {
        this.view = view;
        this.verbindung = verbindung;
        this.lobbyService = lobbyService;
        this.eventBus = eventBus;
        initEvents();
    }

    /**
     * Initialisiert die Event-Handler fuer die UI-Buttons.
     * <p>
     * - Der "Anmelden"-Button loest den Login-Versuch aus.
     * - Der "Registrieren"-Button oeffnet das Registrierungsfenster.
     * - Der "Passwort vergessen"-Link oeffnet die Passwort-Vergessen-Funktion.
     * </p>
     */
    private void initEvents() {
        // Anmelden-Button
        view.getAnmeldenButton().setOnAction(e -> anmelden());

        // Registrieren-Button - oeffnet ein neues Fenster fuer die Registrierung
        view.getRegistrierenButton().setOnAction(e -> openRegistrierung());

        // Passwort vergessen Link
        if (view.getPasswortVergessenLink() != null) {
            view.getPasswortVergessenLink().setOnAction(e -> passwortVergessen());
        }
    }

    /**
     * Oeffnet die Registrierungsfenster.
     * <p>
     * Erstellt eine neue Stage mit der Registrierungsansicht und blendet
     * das aktuelle Fenster aus.
     * </p>
     */
    private void openRegistrierung() {
        try {
            // Neues Fenster fuer die Registrierung erstellen
            Stage regStage = new Stage();

            // Controller fuer die Registrierung erstellen
            RegistrierungController regController = new RegistrierungController(verbindung, view);

            // View fuer die Registrierung erstellen
            RegistrierungView regView = new RegistrierungView(regStage, regController);

            // Hauptfenster ausblenden
            Stage currentStage = (Stage) view.getBenutzernameFeld().getScene().getWindow();
            currentStage.hide();

            // Neues Fenster anzeigen
            regView.show();

        } catch (Exception e) {
            e.printStackTrace();
            view.setStatusNachricht("Fehler beim Oeffnen der Registrierung: " + e.getMessage(), true);
        }
    }

    /**
     * Verarbeitet den Anmeldeversuch.
     * <p>
     * Validiert die Eingaben, erstellt ein LoginDTO und sendet die Anfrage
     * asynchron an den Server.
     * </p>
     */
    private void anmelden() {
        String benutzername = view.getBenutzernameFeld().getText().trim();
        String passwort = view.getPasswortFeld().getText();

        if (benutzername.isEmpty() || passwort.isEmpty()) {
            view.setStatusNachricht("Bitte Benutzername und Passwort eingeben!", true);
            return;
        }

        view.setStatusNachricht("Anmeldung wird verarbeitet...", false);

        LoginDTO loginDTO = new LoginDTO(benutzername, passwort);
        String jsonRequest = Json.toJson(loginDTO);

        new Thread(() -> {
            try {
                String response = verbindung.post("/auth/login", jsonRequest);
                Platform.runLater(() -> verarbeiteLoginAntwort(response));
            } catch (Exception e) {
                Platform.runLater(()
                        -> view.setStatusNachricht("Verbindungsfehler: " + e.getMessage(), true));
            }
        }).start();
    }

    /**
     * Verarbeitet die Server-Antwort auf die Login-Anfrage.
     * <p>
     * Bei Erfolg wird der Spieler in die Lobby weitergeleitet.
     * Bei Fehlern wird die entsprechende Fehlermeldung angezeigt.
     * </p>
     *
     * @param response Die JSON-Antwort vom Server
     */
    private void verarbeiteLoginAntwort(String response) {
        System.out.println("=== verarbeiteLoginAntwort ===");
        System.out.println("Response: " + response);

        try {
            SpielerDTO spieler = Json.fromJson(response, SpielerDTO.class);
            System.out.println("SpielerDTO: " + spieler);

            if (spieler != null && spieler.benutzername() != null) {
                view.setStatusNachricht("Login erfolgreich! Willkommen " + spieler.benutzername() + "!", false);
                System.out.println("Rufe openLobby auf fuer: " + spieler.benutzername());
                openLobby(spieler);
                return;
            }

            ErrorResponse error = Json.fromJson(response, ErrorResponse.class);
            if (error != null && error.message() != null) {
                view.setStatusNachricht(error.message(), true);
            } else {
                view.setStatusNachricht("Unbekannter Fehler bei der Anmeldung", true);
            }
        } catch (Exception e) {
            System.err.println("Fehler beim Parsen: " + e.getMessage());
            view.setStatusNachricht("Fehler beim Verarbeiten der Server-Antwort", true);
        }
    }

    /**
     * Verarbeitet den Registrierungsversuch (wird nicht mehr verwendet,
     * da die Registrierung jetzt in einem separaten Fenster erfolgt).
     * <p>
     * Diese Methode bleibt fuer die Kompatibilitaet erhalten.
     * </p>
     *
     * @deprecated Die Registrierung wird jetzt ueber {@link #openRegistrierung()} in einem separaten Fenster durchgefuehrt.
     */
    @Deprecated
    private void registrieren() {
        String benutzername = view.getBenutzernameFeld().getText().trim();
        String passwort = view.getPasswortFeld().getText();

        if (benutzername.isEmpty() || passwort.isEmpty()) {
            view.setStatusNachricht("Bitte Benutzername und Passwort eingeben!", true);
            return;
        }

        if (passwort.length() < 4) {
            view.setStatusNachricht("Passwort muss mindestens 4 Zeichen haben!", true);
            return;
        }

        if (benutzername.length() < 3) {
            view.setStatusNachricht("Benutzername muss mindestens 3 Zeichen haben!", true);
            return;
        }

        view.setStatusNachricht("Registrierung wird verarbeitet...", false);

        RegisterDTO registerDTO = new RegisterDTO("", "", "", benutzername, passwort, null);
        String jsonRequest = Json.toJson(registerDTO);

        new Thread(() -> {
            try {
                String response = verbindung.post("/auth/register", jsonRequest);
                Platform.runLater(() -> verarbeiteRegisterAntwort(response));
            } catch (Exception e) {
                Platform.runLater(()
                        -> view.setStatusNachricht("Verbindungsfehler: " + e.getMessage(), true));
            }
        }).start();
    }

    /**
     * Verarbeitet die Server-Antwort auf die Registrierungs-Anfrage.
     *
     * @param response Die JSON-Antwort vom Server
     */
    private void verarbeiteRegisterAntwort(String response) {
        System.out.println("=== verarbeiteRegisterAntwort ===");
        System.out.println("Response: " + response);

        try {
            SpielerDTO spieler = Json.fromJson(response, SpielerDTO.class);
            System.out.println("SpielerDTO: " + spieler);

            if (spieler != null && spieler.benutzername() != null) {
                view.setStatusNachricht("Registrierung erfolgreich! Du wirst eingeloggt...", false);
                System.out.println("Rufe openLobby auf fuer: " + spieler.benutzername());
                openLobby(spieler);
                return;
            }

            ErrorResponse error = Json.fromJson(response, ErrorResponse.class);
            if (error != null && error.message() != null) {
                view.setStatusNachricht(error.message(), true);
            } else {
                view.setStatusNachricht("Unbekannter Fehler bei der Registrierung", true);
            }
        } catch (Exception e) {
            System.err.println("Fehler beim Parsen: " + e.getMessage());
            view.setStatusNachricht("Fehler beim Verarbeiten der Server-Antwort", true);
        }
    }

    /**
     * Behandelt den Klick auf "Passwort vergessen?".
     * <p>
     * Oeffnet die Passwort-Vergessen-View in einem neuen Fenster.
     * </p>
     */
    private void passwortVergessen() {
        try {
            // Neues Fenster fuer Passwort-Vergessen oeffnen
            PasswortVergessenView passwortView = new PasswortVergessenView(
                    (Stage) view.getBenutzernameFeld().getScene().getWindow()
            );
            PasswortVergessenController passwortController = new PasswortVergessenController(
                    passwortView, verbindung, view
            );

            // Hauptfenster ausblenden
            Stage currentStage = (Stage) view.getBenutzernameFeld().getScene().getWindow();
            currentStage.hide();

            // Neues Fenster anzeigen
            passwortView.show();

        } catch (Exception e) {
            e.printStackTrace();
            view.setStatusNachricht("Fehler beim Oeffnen der Passwort-Vergessen-Funktion: " + e.getMessage(), true);
        }
    }

    /**
     * Oeffnet die Lobby-Ansicht nach erfolgreichem Login.
     * <p>
     * Die Lobby ersetzt den Inhalt der bestehenden Stage.
     * </p>
     *
     * @param spieler Der eingeloggte Spieler
     */
    private void openLobby(SpielerDTO spieler) {
        System.out.println("=== openLobby() ===");
        System.out.println("Spieler: " + spieler);

        Stage currentStage = (Stage) view.getBenutzernameFeld().getScene().getWindow();
        System.out.println("Stage: " + currentStage);

        ClientSession session = new ClientSession(spieler.benutzername());
        LobbyController lobbyController =
                new LobbyController(verbindung, spieler, lobbyService, session);
        System.out.println("LobbyController erstellt");

        // LobbyView ersetzt den Inhalt der aktuellen Stage
        LobbyView lobbyView = new LobbyView(currentStage, spieler, lobbyController);
        System.out.println("LobbyView erstellt");

        System.out.println("=== openLobby() ENDE ===");
    }
}