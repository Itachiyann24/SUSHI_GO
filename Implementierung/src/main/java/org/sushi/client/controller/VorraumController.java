package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.LoginDTO;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.util.Json;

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
    }

    /**
     * Verarbeitet den Anmeldeversuch.
     * 
     * Sendet eine POST-Anfrage an /api/login mit Benutzername und Passwort.
     * Entspricht Lastenheft /LF20 (Zugriffsverwaltung) und /NF180 (Validierung).
     */
    private void anmelden() {
        String benutzername = view.getBenutzernameFeld().getText().trim();
        String passwort = view.getPasswortFeld().getText();

        // Client-seitige Validierung (/NF180)
        if (benutzername.isEmpty() || passwort.isEmpty()) {
            view.setStatusNachricht("Bitte Benutzername und Passwort eingeben!", true);
            return;
        }

        view.setStatusNachricht("Anmeldung wird verarbeitet...", false);

        // LoginDTO mit Klartext-Passwort (wird serverseitig gehasht)
        LoginDTO loginDTO = new LoginDTO(benutzername, passwort);
        String jsonRequest = Json.toJson(loginDTO);

        // Asynchrone Verarbeitung, damit UI nicht blockiert
        new Thread(() -> {
            try {
                String response = verbindung.post("/auth/login", jsonRequest);
                Platform.runLater(() -> verarbeiteLoginAntwort(response));
            } catch (Exception e) {
                Platform.runLater(() -> 
                    view.setStatusNachricht("Verbindungsfehler: " + e.getMessage(), true));
            }
        }).start();
    }

    /**
     * Verarbeitet die Server-Antwort auf die Login-Anfrage.
     * 
     * @param response Die JSON-Antwort des Servers
     */
    private void verarbeiteLoginAntwort(String response) {
        try {
            // Versuche zuerst, ob es ein SpielerDTO ist (Login erfolgreich)
            SpielerDTO spieler = Json.fromJson(response, SpielerDTO.class);
            if (spieler != null && spieler.benutzername() != null) {
                view.setStatusNachricht("Login erfolgreich! Willkommen " + spieler.benutzername() + "!", false);
                // TODO: Hier LobbyView öffnen
                // LobbyView lobbyView = new LobbyView(stage, spieler);
                // new LobbyController(lobbyView, verbindung, spieler);
                return;
            }
            
            // Sonst prüfen auf ErrorResponse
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
     * 
     * Sendet eine POST-Anfrage an /api/register mit den Benutzerdaten.
     * Entspricht Lastenheft /LF20 (Zugriffsverwaltung).
     */
    private void registrieren() {
        String benutzername = view.getBenutzernameFeld().getText().trim();
        String passwort = view.getPasswortFeld().getText();

        // Client-seitige Validierung (/NF180)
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

        // RegisterDTO erstellen (Pflichtfelder: benutzerName und passwort)
        // Optional: vorName, nachName, email können später hinzugefügt werden
        RegisterDTO registerDTO = new RegisterDTO("", "", "", benutzername, passwort);
        String jsonRequest = Json.toJson(registerDTO);

        new Thread(() -> {
            try {
                String response = verbindung.post("/auth/register", jsonRequest);
                Platform.runLater(() -> verarbeiteRegisterAntwort(response));
            } catch (Exception e) {
                Platform.runLater(() -> 
                    view.setStatusNachricht("Verbindungsfehler: " + e.getMessage(), true));
            }
        }).start();
    }

    /**
     * Verarbeitet die Server-Antwort auf die Registrierungs-Anfrage.
     * 
     * @param response Die JSON-Antwort des Servers
     */
    private void verarbeiteRegisterAntwort(String response) {
        try {
            // Erfolgreiche Registrierung liefert einen SpielerDTO
            SpielerDTO spieler = Json.fromJson(response, SpielerDTO.class);
            if (spieler != null && spieler.benutzername() != null) {
                view.setStatusNachricht("Registrierung erfolgreich! Du kannst dich jetzt anmelden.", false);
                view.clearFields();
                return;
            }
            
            // Fehlerfall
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
}