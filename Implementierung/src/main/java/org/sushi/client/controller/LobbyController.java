package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.dto.ErstelleRaumDTO;
import org.sushi.shared.dto.JoinRoomDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.util.Json;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller für die Lobby-Ansicht.
 *
 * Diese Klasse ist verantwortlich für die gesamte Geschäftslogik der Lobby.
 * Sie verarbeitet Benutzeraktionen wie:
 * - Zurück zum Login
 * - Abmelden
 * - Raum erstellen (mit Timer)
 * - Raum beitreten
 * - Bestenliste laden
 * - Raumliste laden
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
     * Lädt die Raumliste und die Bestenliste vom Server.
     */
    public void onViewReady() {
        loadRoomsFromServer();   // Räume vom Server laden
        loadTop10();             // Bestenliste laden
    }

    /**
     * Geht zurück zum Login-Bildschirm.
     * Schließt die Lobby.
     */
    public void goBack() {
        System.out.println("Zurück zum Login...");
        if (view != null) {
            Stage stage = view.getStage();
            stage.close();
        }
        // Platform.exit();  // Auskommentiert - App bleibt offen
    }

    /**
     * Meldet den aktuellen Spieler ab.
     */
    public void logout() {
        System.out.println("Abmelden...");
        // Platform.exit();  // Auskommentiert - App bleibt offen
    }

    /**
     * Öffnet einen Dialog zum Erstellen eines neuen Spielraums.
     * Enthält Felder für:
     * - Raumname (Pflicht)
     * - Passwort (optional)
     * - Maximale Spielerzahl (2-5)
     * - Timer (15s, 30s, 60s, unbegrenzt)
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

        // Maximale Spieler (2-5)
        ComboBox<Integer> spielerCombo = new ComboBox<>();
        spielerCombo.getItems().addAll(2, 3, 4, 5);
        spielerCombo.setValue(4);

        // ========== TIMER COMBOBOX ==========
        ComboBox<Integer> timerCombo = new ComboBox<>();
        timerCombo.getItems().addAll(15, 30, 60, 0);
        timerCombo.setValue(30);
        timerCombo.setCellFactory(param -> new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item == 0 ? "Unbegrenzt" : item + " Sekunden");
                }
            }
        });
        timerCombo.setButtonCell(timerCombo.getCellFactory().call(null));

        // Layout hinzufügen
        grid.add(new Label("Raumname:*"), 0, 0);
        grid.add(raumNameField, 1, 0);
        grid.add(new Label("Passwort:"), 0, 1);
        grid.add(passwortField, 1, 1);
        grid.add(new Label("Max. Spieler:"), 0, 2);
        grid.add(spielerCombo, 1, 2);
        grid.add(new Label("Timer (Sekunden):"), 0, 3);
        grid.add(timerCombo, 1, 3);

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
            int timer = timerCombo.getValue();

            sendCreateRoomRequest(raumName, passwort, maxSpieler, timer);
        }
    }

    /**
     * Sendet die Anfrage zum Erstellen eines Raums an den Server.
     *
     * @param raumName Name des neuen Raums
     * @param passwort Optionales Passwort (leer = öffentlich)
     * @param maxSpieler Maximale Anzahl der Spieler (2-5)
     * @param timer Timer-Einstellung in Sekunden (0 = unbegrenzt)
     */
    private void sendCreateRoomRequest(String raumName, String passwort, int maxSpieler, int timer) {
        ErstelleRaumDTO dto = new ErstelleRaumDTO(raumName, passwort, maxSpieler, timer, aktuellerSpieler.benutzername());
        String jsonRequest = Json.toJson(dto);

        new Thread(() -> {
            try {
                String response = verbindung.post("/rooms/create", jsonRequest);
                SpielRaumDTO neuerRaum = Json.fromJson(response, SpielRaumDTO.class);

                Platform.runLater(() -> {
                    view.showInfo("Raum '" + neuerRaum.name() + "' wurde erfolgreich erstellt!");
                    loadRoomsFromServer();  // Raumliste aktualisieren
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.showError("Fehler beim Erstellen des Raums: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Lädt die Liste der verfügbaren Räume vom Server.
     */
    public void loadRoomsFromServer() {
        new Thread(() -> {
            try {
                String response = verbindung.get("/rooms/list");
                System.out.println("Räume vom Server: " + response);

                if (response == null || response.isEmpty() || response.trim().isEmpty()) {
                    System.out.println("Keine Räume vom Server empfangen");
                    Platform.runLater(() -> {
                        if (view != null) {
                            view.clearRooms();
                        }
                    });
                    return;
                }

                List<SpielRaumDTO> raeume = Json.fromJsonArray(response, SpielRaumDTO.class);

                if (raeume == null) {
                    System.out.println("Konnte Räume nicht parsen");
                    Platform.runLater(() -> {
                        if (view != null) {
                            view.clearRooms();
                        }
                    });
                    return;
                }

                Platform.runLater(() -> {
                    if (view != null) {
                        updateRoomList(raeume);
                    }
                });
            } catch (Exception e) {
                System.err.println("Fehler beim Laden der Räume: " + e.getMessage());
                Platform.runLater(() -> {
                    if (view != null) {
                        loadTestData();
                    }
                });
            }
        }).start();
    }

    /**
     * Aktualisiert die Anzeige der Raumliste.
     *
     * @param raeume Liste der Räume vom Server
     */
    private void updateRoomList(List<SpielRaumDTO> raeume) {
        if (raeume == null) {
            view.clearRooms();
            return;
        }

        view.clearRooms();

        for (SpielRaumDTO raum : raeume) {
            String status;
            int aktuelleSpieler = raum.spielerList() != null ? raum.spielerList().size() : 0;

            if (aktuelleSpieler >= raum.maxSpieler()) {
                status = "voll";
            } else {
                status = "offen";
            }

            boolean hasPassword = raum.passwort() != null && !raum.passwort().isEmpty();
            String hostName = raum.host() != null ? raum.host().benutzername() : "Unbekannt";

            view.addRoomCard(
                    raum.name(),
                    hostName,
                    aktuelleSpieler,
                    raum.maxSpieler(),
                    status,
                    hasPassword
            );
        }
    }

    /**
     * Tritt einem bestehenden Spielraum bei.
     *
     * @param roomName Der Name des Spielraums, dem beigetreten werden soll
     */
    public void joinRoom(String roomName) {
        System.out.println("Beitreten zu: " + roomName);

        // Passwort-Dialog für private Räume (optional)
        // TODO: Prüfen ob Raum privat ist und Passwort abfragen
        String passwort = "";

        sendJoinRoomRequest(roomName, passwort);
    }

    /**
     * Sendet die Anfrage zum Beitreten zu einem Raum an den Server.
     *
     * @param raumName Name des Raums
     * @param passwort Passwort (für private Räume)
     */
    private void sendJoinRoomRequest(String raumName, String passwort) {
        JoinRoomDTO dto = new JoinRoomDTO(raumName, aktuellerSpieler.benutzername(), passwort);
        String jsonRequest = Json.toJson(dto);

        new Thread(() -> {
            try {
                String response = verbindung.post("/rooms/join", jsonRequest);
                System.out.println("JoinRoom Antwort: " + response);

                // Antwort parsen (erwartet: {"status":"joined", "raumName":"..."})
                // TODO: Bei Erfolg SpielRaumView öffnen

                Platform.runLater(() -> {
                    view.showInfo("Du bist dem Raum '" + raumName + "' beigetreten!");
                    loadRoomsFromServer();  // Raumliste aktualisieren
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.showError("Fehler beim Beitreten: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Lädt die Top 10 Bestenliste vom Server.
     */
    public void loadTop10() {
        new Thread(() -> {
            try {
                String response = verbindung.get("/bestspieler");
                System.out.println("Top10 Antwort: " + response);

                if (response == null || response.isEmpty() || response.trim().isEmpty()) {
                    System.out.println("Keine Top10 Daten empfangen");
                    Platform.runLater(() -> {
                        if (view != null) {
                            loadTestDataTop10();
                        }
                    });
                    return;
                }

                List<BestSpieler> top10 = Json.fromJsonArray(response, BestSpieler.class);

                if (top10 == null) {
                    Platform.runLater(() -> {
                        if (view != null) {
                            loadTestDataTop10();
                        }
                    });
                    return;
                }

                Platform.runLater(() -> {
                    if (view != null) {
                        updateTop10Display(top10);
                    }
                });
            } catch (Exception e) {
                System.err.println("Fehler beim Laden der Top10: " + e.getMessage());
                Platform.runLater(() -> {
                    if (view != null) {
                        loadTestDataTop10();
                    }
                });
            }
        }).start();
    }

    /**
     * Aktualisiert die Anzeige der Bestenliste.
     *
     * @param top10 Liste der besten Spieler
     */
    private void updateTop10Display(List<BestSpieler> top10) {
        if (top10 == null) {
            loadTestDataTop10();
            return;
        }

        List<String> rankings = new ArrayList<>();

        for (int i = 0; i < top10.size(); i++) {
            BestSpieler spieler = top10.get(i);
            String medal;
            switch (i) {
                case 0:
                    medal = "🥇 ";
                    break;
                case 1:
                    medal = "🥈 ";
                    break;
                case 2:
                    medal = "🥉 ";
                    break;
                default:
                    medal = (i + 1) + ". ";
            }
            rankings.add(medal + spieler.benutzerName() + " - " +
                    spieler.anzahlGewonneneSpiele() + " Siege");
        }

        view.updateTop10(rankings);
    }

    /**
     * Lädt Testdaten für die Top 10 (Fallback wenn Server nicht erreichbar).
     */
    private void loadTestDataTop10() {
        List<String> rankings = List.of(
                "🥇 Wasabi_King - 2450 Siege",
                "🥈 Chef_Takeshi - 2380 Siege",
                "🥉 Sushi_Master - 2210 Siege",
                "4. Makii_Roll - 2100 Siege",
                "5. Tempura_Lover - 1980 Siege"
        );
        view.updateTop10(rankings);
    }

    /**
     * Lädt Testdaten für die Lobby-Anzeige (Fallback wenn Server nicht erreichbar).
     */
    private void loadTestData() {
        if (view == null) return;

        view.addRoomCard("🍣 Sushi Masters", "Chef_Takeshi", 2, 4, "offen", false);
        view.addRoomCard("🍱 Beginner's Table", "Noob_Ninja", 4, 5, "voll", false);
        view.addRoomCard("🥢 Pro League", "Wasabi_King", 3, 5, "im spiel", false);
        view.addRoomCard("👨‍🍳 Chef_Takeshi", "Makii_Roll", 1, 4, "offen", true);
        view.addRoomCard("🍤 Tempura Palace", "TempuraMaster", 2, 3, "offen", false);
        view.addRoomCard("🐟 Sashimi House", "SashimiChef", 5, 5, "voll", true);
    }
}