package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.dto.ErstelleRaumDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.util.Json;

import java.util.List;
import java.util.Optional;

/**
 * Controller für die Lobby-Ansicht.
 *
 * Diese Klasse ist verantwortlich für die gesamte Geschäftslogik der Lobby.
 * Sie verarbeitet Benutzeraktionen wie:
 * - Zurück zum Login
 * - Abmelden
 * - Raum erstellen
 * - Raum beitreten
 *
 * @author SEP Gruppe 06
 * @version 2.0
 * @see LobbyView
 * @see ClientVerbindung
 */
public class LobbyController {

    /** Die HTTP-Verbindung zum Server für API-Aufrufe */
    private final ClientVerbindung verbindung;

    /** Der aktuell eingeloggte Spieler (DTO mit Benutzername und Status) */
    private final SpielerDTO aktuellerSpieler;

    /** Die zugehörige View-Instanz für UI-Updates */
    private LobbyView view;

    /**
     * Konstruktor für den LobbyController.
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param spieler Der eingeloggte Spieler (DTO)
     */
    public LobbyController(ClientVerbindung verbindung, SpielerDTO spieler) {
        this.verbindung = verbindung;
        this.aktuellerSpieler = spieler;
    }

    /**
     * Setzt die View-Referenz für diesen Controller.
     * Wird von der LobbyView nach ihrer Initialisierung aufgerufen.
     *
     * @param view Die LobbyView-Instanz
     */
    public void setView(LobbyView view) {
        this.view = view;
    }

    /**
     * Wird aufgerufen, nachdem die UI vollständig initialisiert ist.
     * Lädt die Testdaten für Räume und Bestenliste.
     */
    public void onViewReady() {
        loadTestData();
    }

    /**
     * Geht zurück zum Login-Bildschirm.
     * Schließt die Lobby und beendet die Anwendung (für Testzwecke).
     */
    public void goBack() {
        System.out.println("Zurück zum Login...");

        if (view != null) {
            Stage stage = view.getStage();
            stage.close();
        }

        // Für Test: Anwendung beenden
        Platform.exit();
    }

    /**
     * Meldet den aktuellen Spieler ab und schließt die Anwendung.
     */
    public void logout() {
        System.out.println("Abmelden...");
        Platform.exit();
    }

    /**
     * Öffnet einen Dialog zum Erstellen eines neuen Spielraums.
     */
    public void createRoom() {
        // Dialog für Raumerstellung
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Neuen Spielraum erstellen");
        dialog.setHeaderText("Raumdetails eingeben");

        ButtonType erstellenBtn = new ButtonType("Erstellen", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(erstellenBtn, ButtonType.CANCEL);

        // Layout für den Dialog
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Eingabefelder
        TextField raumNameField = new TextField();
        raumNameField.setPromptText("z.B. Sushi Masters");

        PasswordField passwortField = new PasswordField();
        passwortField.setPromptText("Optional (leer = öffentlich)");

        ComboBox<Integer> spielerCombo = new ComboBox<>();
        spielerCombo.getItems().addAll(2, 3, 4, 5);
        spielerCombo.setValue(4);

        grid.add(new Label("Raumname:*"), 0, 0);
        grid.add(raumNameField, 1, 0);
        grid.add(new Label("Passwort:"), 0, 1);
        grid.add(passwortField, 1, 1);
        grid.add(new Label("Max. Spieler:"), 0, 2);
        grid.add(spielerCombo, 1, 2);

        dialog.getDialogPane().setContent(grid);

        // Validierung: Raumname darf nicht leer sein
        Button okButton = (Button) dialog.getDialogPane().lookupButton(erstellenBtn);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (raumNameField.getText().trim().isEmpty()) {
                view.showError("Bitte geben Sie einen Raumnamen ein!");
                event.consume();
            }
        });

        // Dialog anzeigen und auf Ergebnis warten
        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == erstellenBtn) {
            String raumName = raumNameField.getText().trim();
            String passwort = passwortField.getText();
            int maxSpieler = spielerCombo.getValue();

            sendCreateRoomRequest(raumName, passwort, maxSpieler);
        }
    }

    /**
     * Sendet die Anfrage zum Erstellen eines Raums an den Server.
     *
     * @param raumName Name des neuen Raums
     * @param passwort Optionales Passwort (leer = öffentlich)
     * @param maxSpieler Maximale Anzahl der Spieler (2-5)
     */
    private void sendCreateRoomRequest(String raumName, String passwort, int maxSpieler) {
        ErstelleRaumDTO dto = new ErstelleRaumDTO(raumName, passwort, maxSpieler, aktuellerSpieler.benutzername());
        String jsonRequest = Json.toJson(dto);

        new Thread(() -> {
            try {
                String response = verbindung.post("/rooms/create", jsonRequest);
                SpielRaumDTO neuerRaum = Json.fromJson(response, SpielRaumDTO.class);

                Platform.runLater(() -> {
                    view.showInfo("Raum '" + neuerRaum.name() + "' wurde erfolgreich erstellt!");
                    refreshRoomList();
                    // TODO: SpielRaumView öffnen
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.showError("Fehler beim Erstellen des Raums: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Lädt die Raumliste neu vom Server.
     */
    private void refreshRoomList() {
        // TODO: GET /rooms/list aufrufen und view.addRoomCard() für jede Salle
        System.out.println("Raumliste aktualisieren...");
    }

    /**
     * Tritt einem bestehenden Spielraum bei.
     *
     * @param roomName Der Name des Spielraums, dem beigetreten werden soll
     */
    public void joinRoom(String roomName) {
        System.out.println("Beitreten zu: " + roomName);
        // TODO: API-Aufruf zum Beitreten eines Raums
    }

    /**
     * Lädt Testdaten für die Lobby-Anzeige.
     * Diese Methode enthält DEMO-Daten für:
     * - Verfügbare Spielräume (mit Status: offen, voll, im spiel)
     * - Top 10 Bestenliste (5 Einträge)
     */
    private void loadTestData() {
        if (view == null) return;

        // ========== DEMO-DATEN FÜR VERFÜGBARE RÄUME ==========
        view.addRoomCard("🍣 Sushi Masters", "Chef_Takeshi", 2, 4, "offen", false);
        view.addRoomCard("🍱 Beginner's Table", "Noob_Ninja", 4, 5, "voll", false);
        view.addRoomCard("🥢 Pro League", "Wasabi_King", 3, 5, "im spiel", false);
        view.addRoomCard("👨‍🍳 Chef_Takeshi", "Makii_Roll", 1, 4, "offen", true);
        view.addRoomCard("🍤 Tempura Palace", "TempuraMaster", 2, 3, "offen", false);
        view.addRoomCard("🐟 Sashimi House", "SashimiChef", 5, 5, "voll", true);

        // ========== DEMO-DATEN FÜR DIE TOP 10 BESTENLISTE ==========
        view.updateTop10(List.of(
                "🥇 Wasabi_King - 2450 pts",
                "🥈 Chef_Takeshi - 2380 pts",
                "🥉 Sushi_Master - 2210 pts",
                "4. Makii_Roll - 2100 pts",
                "5. Tempura_Lover - 1980 pts"
        ));
    }
}