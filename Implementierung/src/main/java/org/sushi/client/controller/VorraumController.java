package org.sushi.client.controller;

import org.sushi.client.gui.PasswortVergessenView;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.LoginDTO;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.util.Json;

import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * Controller für den Vorraum (Login/Registrierungs-Bereich).
 *
 * Verarbeitet Benutzereingaben, validiert sie client-seitig und kommuniziert
 * mit dem Server über HTTP-Requests (Lastenheft /NF150).
 *
 * @author Pascal Nague
 * @version 1.0
 * @see VorraumView
 * @see ClientVerbindung
 */
public class VorraumController {

    private final VorraumView view;
    private final ClientVerbindung verbindung;

    /**
     * Konstruktor für den VorraumController.
     *
     * @param view Die zugehörige View
     * @param verbindung Die HTTP-Verbindung zum Server
     */
    public VorraumController(VorraumView view, ClientVerbindung verbindung) {
        this.view = view;
        this.verbindung = verbindung;
        initEvents();
    }

    /**
     * Initialisiert die Event-Handler für die UI-Buttons.
     */
    private void initEvents() {
        view.getAnmeldenButton().setOnAction(e -> anmelden());
        view.getRegistrierenButton().setOnAction(e -> registrieren());
        if (view.getPasswortVergessenLink() != null) {
            view.getPasswortVergessenLink().setOnAction(e -> passwortVergessen());
        }
    }

    /**
     * Verarbeitet den Anmeldeversuch.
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
     */
    private void verarbeiteLoginAntwort(String response) {
        try {
            SpielerDTO spieler = Json.fromJson(response, SpielerDTO.class);
            if (spieler != null && spieler.benutzername() != null) {
                view.setStatusNachricht("Login erfolgreich! Willkommen " + spieler.benutzername() + "!", false);
                return;
            }

            ErrorResponse error = Json.fromJson(response, ErrorResponse.class);
            if (error != null && error.message() != null) {
                view.setStatusNachricht(error.message(), true);
            } else {
                view.setStatusNachricht("Unbekannter Fehler bei der Anmeldung", true);
            }
        } catch (Exception e) {
            view.setStatusNachricht("Fehler beim Verarbeiten der Server-Antwort", true);
        }
    }

    /**
     * Verarbeitet den Registrierungsversuch.
     */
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

        RegisterDTO registerDTO = new RegisterDTO("", "", "", benutzername, passwort);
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
     */
    private void verarbeiteRegisterAntwort(String response) {
        try {
            SpielerDTO spieler = Json.fromJson(response, SpielerDTO.class);
            if (spieler != null && spieler.benutzername() != null) {
                view.setStatusNachricht("Registrierung erfolgreich! Du kannst dich jetzt anmelden.", false);
                view.clearFields();
                return;
            }

            ErrorResponse error = Json.fromJson(response, ErrorResponse.class);
            if (error != null && error.message() != null) {
                view.setStatusNachricht(error.message(), true);
            } else {
                view.setStatusNachricht("Unbekannter Fehler bei der Registrierung", true);
            }
        } catch (Exception e) {
            view.setStatusNachricht("Fehler beim Verarbeiten der Server-Antwort", true);
        }
    }

    /**
     * Behandelt den Klick auf "Passwort vergessen?". Öffnet die
     * Passwort-Vergessen-View.
     */
    private void passwortVergessen() {
        try {
            // Neues Fenster für Passwort-Vergessen öffnen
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
            view.setStatusNachricht("Fehler beim Öffnen der Passwort-Vergessen-Funktion: " + e.getMessage(), true);
        }
    }
}
