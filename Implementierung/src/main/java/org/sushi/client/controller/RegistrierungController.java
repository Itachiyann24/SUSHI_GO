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
 * Controller fuer die Registrierung.
 * <p>
 * Diese Klasse ist verantwortlich fuer die Verarbeitung der Benutzerregistrierung.
 * Sie validiert die Eingaben des Benutzers, sendet die Registrierungsdaten
 * asynchron an den Server und verarbeitet die Serverantwort.
 * </p>
 * <p>
 * Zu den Aufgaben gehoeren:
 * <ul>
 *   <li>Validierung der Eingabefelder (Benutzername, Passwort, E-Mail, etc.)</li>
 *   <li>Erstellung eines RegisterDTO-Objekts mit allen Benutzerdaten</li>
 *   <li>Asynchrone Kommunikation mit dem Server ueber HTTP</li>
 *   <li>Verarbeitung von Erfolgs- und Fehlermeldungen</li>
 *   <li>Rueckkehr zur Login-Ansicht bei Erfolg</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see RegistrierungView
 * @see VorraumView
 * @see ClientVerbindung
 * @see RegisterDTO
 * @see SpielerDTO
 */
public class RegistrierungController {

    /** Die HTTP-Verbindung zum Server */
    private final ClientVerbindung verbindung;

    /** Die VorraumView fuer die Rueckkehr zum Login */
    private final VorraumView vorraumView;

    /** Die zugehoerige View fuer die Registrierung */
    private RegistrierungView view;

    /**
     * Konstruktor fuer den RegistrierungController.
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param vorraumView Die VorraumView fuer die Rueckkehr zum Login
     */
    public RegistrierungController(ClientVerbindung verbindung, VorraumView vorraumView) {
        this.verbindung = verbindung;
        this.vorraumView = vorraumView;
    }

    /**
     * Setzt die View-Referenz fuer diesen Controller.
     *
     * @param view Die RegistrierungView-Instanz
     */
    public void setView(RegistrierungView view) {
        this.view = view;
    }

    /**
     * Verarbeitet die Registrierung.
     * <p>
     * Diese Methode fuehrt folgende Schritte durch:
     * <ol>
     *   <li>Auslesen und Trimmen aller Eingabefelder</li>
     *   <li>Debug-Ausgabe der eingegebenen Daten</li>
     *   <li>Validierung der Eingaben (Pflichtfelder, Mindestlaenge, Passwort-Uebereinstimmung)</li>
     *   <li>Erstellung eines RegisterDTO-Objekts mit allen Daten inkl. Avatar-Pfad</li>
     *   <li>Asynchrones Senden der Anfrage an den Server</li>
     *   <li>Verarbeitung der Serverantwort</li>
     * </ol>
     * </p>
     */
    public void registrieren() {
        // Eingabefelder auslesen
        String benutzername = view.getBenutzernameFeld().getText().trim();
        String passwort = view.getPasswortFeld().getText();
        String passwortWiederholen = view.getPasswortWiederholenFeld().getText();
        String vorName = view.getVorNameFeld().getText().trim();
        String nachName = view.getNachNameFeld().getText().trim();
        String email = view.getEmailFeld().getText().trim();
        String avatarPath = view.getSelectedAvatarPath();

        // Debug-Ausgaben
        System.out.println("=== Registrierung ===");
        System.out.println("Benutzername: " + benutzername);
        System.out.println("Vorname: " + vorName);
        System.out.println("Nachname: " + nachName);
        System.out.println("Email: " + email);
        System.out.println("Avatar: " + avatarPath);

        // Validierung der Eingaben
        if (benutzername.isEmpty() || passwort.isEmpty() || vorName.isEmpty() || nachName.isEmpty()) {
            view.setStatusNachricht("Bitte alle Felder ausfuellen!", true);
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
            view.setStatusNachricht("Passwoerter stimmen nicht ueberein!", true);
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
     * <p>
     * Diese Methode prueft zunaechst, ob die Antwort eine Fehlermeldung enthaelt.
     * Bei Erfolg wird der Spieler aus der Antwort geparst und der Benutzer
     * nach einer kurzen Verzoegerung zum Login zurueckgeleitet.
     * Bei Fehlern wird die entsprechende Fehlermeldung in der View angezeigt.
     * </p>
     *
     * @param response Die JSON-Antwort vom Server
     */
    private void verarbeiteRegisterAntwort(String response) {
        // Button wieder aktivieren
        view.getRegistrierenButton().setDisable(false);

        try {
            // Pruefen ob es eine Fehlermeldung ist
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

                // Fenster nach 1.5 Sekunden schliessen und zum Login zurueckkehren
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
     * Zurueck zum Login.
     * <p>
     * Schliesst die Registrierungsfenster und zeigt die VorraumView an.
     * </p>
     */
    public void zurueck() {
        view.close();
        if (vorraumView != null) {
            vorraumView.show();
        }
    }
}