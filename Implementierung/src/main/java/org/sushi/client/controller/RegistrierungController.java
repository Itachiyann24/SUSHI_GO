package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.gui.RegistrierungView;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.util.Json;

/**
 * Controller für die Registrierung.
 * Verwaltet die Registrierung eines neuen Spielers.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class RegistrierungController {

    /** Die HTTP-Verbindung zum Server */
    private final ClientVerbindung verbindung;

    /** Die VorraumView für die Rückkehr zum Login */
    private final VorraumView vorraumView;

    /** Die zugehörige View für die Registrierung */
    private RegistrierungView view;

    /**
     * Konstruktor für den RegistrierungController.
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param vorraumView Die VorraumView für die Rückkehr zum Login
     */
    public RegistrierungController(ClientVerbindung verbindung, VorraumView vorraumView) {
        this.verbindung = verbindung;
        this.vorraumView = vorraumView;
    }

    /**
     * Setzt die View-Referenz für diesen Controller.
     *
     * @param view Die RegistrierungView-Instanz
     */
    public void setView(RegistrierungView view) {
        this.view = view;
    }

    /**
     * Verarbeitet die Registrierung.
     * Validiert die Eingaben und sendet die Daten an den Server.
     */
    public void registrieren() {
        // Eingabefelder auslesen
        String benutzername = view.getBenutzernameFeld().getText().trim();
        String passwort = view.getPasswortFeld().getText();
        String passwortWiederholen = view.getPasswortWiederholenFeld().getText();
        String vorName = view.getVorNameFeld().getText().trim();
        String nachName = view.getNachNameFeld().getText().trim();
        String email = view.getEmailFeld().getText().trim();
        String avatarPath = view.getSelectedAvatarPath();  // NEU: Avatar-Pfad aus der View holen

        // Debug-Ausgaben
        System.out.println("=== Registrierung ===");
        System.out.println("Benutzername: " + benutzername);
        System.out.println("Vorname: " + vorName);
        System.out.println("Nachname: " + nachName);
        System.out.println("Email: " + email);
        System.out.println("Avatar: " + avatarPath);

        // Validierung der Eingaben
        if (benutzername.isEmpty() || passwort.isEmpty() || vorName.isEmpty() || nachName.isEmpty()) {
            view.setStatusNachricht("Bitte alle Felder ausfüllen!", true);
            return;
        }

        if (benutzername.length() < 3) {
            view.setStatusNachricht("Benutzername muss mindestens 3 Zeichen haben!", true);
            return;
        }

        if (passwort.length() < 4) {
            view.setStatusNachricht("Passwort muss mindestens 4 Zeichen haben!", true);
            return;
        }

        if (!passwort.equals(passwortWiederholen)) {
            view.setStatusNachricht("Passwörter stimmen nicht überein!", true);
            return;
        }

        // Status aktualisieren und Button deaktivieren
        view.setStatusNachricht("Registrierung wird verarbeitet...", false);
        view.getRegistrierenButton().setDisable(true);

        // RegisterDTO mit Avatar-Pfad erstellen
        RegisterDTO registerDTO = new RegisterDTO(vorName, nachName, email, benutzername, passwort, avatarPath);
        String jsonRequest = Json.toJson(registerDTO);
        System.out.println("JSON Request: " + jsonRequest);

        // Asynchrone Anfrage an den Server
        new Thread(() -> {
            try {
                String response = verbindung.post("/auth/register", jsonRequest);
                Platform.runLater(() -> verarbeiteRegisterAntwort(response));
            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.setStatusNachricht("Verbindungsfehler: " + e.getMessage(), true);
                    view.getRegistrierenButton().setDisable(false);
                });
            }
        }).start();
    }

    /**
     * Verarbeitet die Server-Antwort auf die Registrierungs-Anfrage.
     *
     * @param response Die JSON-Antwort vom Server
     */
    private void verarbeiteRegisterAntwort(String response) {
        // Button wieder aktivieren
        view.getRegistrierenButton().setDisable(false);

        try {
            // Prüfen ob es eine Fehlermeldung ist
            if (response.contains("\"success\":false")) {
                ErrorResponse error = Json.fromJson(response, ErrorResponse.class);
                if (error != null && error.message() != null) {
                    view.setStatusNachricht(error.message(), true);
                    return;
                }
            }

            // Versuche SpielerDTO zu parsen
            SpielerDTO spieler = Json.fromJson(response, SpielerDTO.class);

            if (spieler != null && spieler.benutzername() != null) {
                view.setStatusNachricht("Registrierung erfolgreich! Du wirst zum Login weitergeleitet...", false);

                // Fenster nach 1.5 Sekunden schließen und zum Login zurückkehren
                new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                        Platform.runLater(() -> {
                            view.close();
                            if (vorraumView != null) {
                                vorraumView.show();
                                vorraumView.setStatusNachricht("Konto erfolgreich erstellt! Bitte anmelden.", false);
                                vorraumView.clearFields();
                            }
                        });
                    } catch (InterruptedException e) {
                        // Ignorieren
                    }
                }).start();
            } else {
                view.setStatusNachricht("Unbekannter Fehler bei der Registrierung", true);
            }
        } catch (Exception e) {
            System.err.println("Fehler beim Parsen: " + e.getMessage());
            view.setStatusNachricht("Fehler beim Verarbeiten der Server-Antwort: " + e.getMessage(), true);
        }
    }

    /**
     * Zurück zum Login.
     * Schließt die Registrierungsfenster und zeigt die VorraumView an.
     */
    public void zurueck() {
        view.close();
        if (vorraumView != null) {
            vorraumView.show();
        }
    }
}