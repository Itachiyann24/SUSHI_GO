package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.h2.engine.Session;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.gui.WarteraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.BestSpieler;
import org.sushi.shared.dto.DeleteRoomDTO;
import org.sushi.shared.dto.ErstelleRaumDTO;
import org.sushi.shared.dto.JoinRoomDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.dto.StartGameDTO;
import org.sushi.util.Json;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller fuer die Lobby-Ansicht.
 *
 * Diese Klasse ist verantwortlich fuer die gesamte Geschaeftslogik der Lobby.
 * Sie verarbeitet Benutzeraktionen wie:
 * - Zurueck zum Login
 * - Abmelden
 * - Raum erstellen (mit Timer)
 * - Raum beitreten
 * - Raum loeschen (nur Host)
 * - Spiel starten (nur Host)
 * - Bestenliste laden
 * - Raumliste laden
 *
 * @author SEP Gruppe 06
 * @version 2.0
 * @see LobbyView
 * @see ClientVerbindung
 */
public class LobbyController {

    /** Die HTTP-Verbindung zum Server fuer API-Aufrufe */
    private final ClientVerbindung verbindung;

    /** Der aktuell eingeloggte Spieler (DTO mit Benutzername und Status) */
    private final SpielerDTO aktuellerSpieler;

    /** Die zugehoerige View-Instanz fuer UI-Updates */
    private LobbyView view;

    /** Der LobbyService fuer die Raumverwaltung */
    private final LobbyService lobbyService;

    /** Die ClientSession fuer die Sitzungsverwaltung */
    private final ClientSession session;

    /**
     * Konstruktor fuer den LobbyController.
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param spieler Der eingeloggte Spieler (DTO)
     * @param lobbyService Der LobbyService
     * @param session Die ClientSession
     */
    public LobbyController(ClientVerbindung verbindung, SpielerDTO spieler, LobbyService lobbyService, ClientSession session) {
        this.verbindung = verbindung;
        this.aktuellerSpieler = spieler;
        this.lobbyService = lobbyService;
        this.session = session;
    }

    /**
     * Setzt die View-Referenz fuer diesen Controller.
     * Wird von der LobbyView nach ihrer Initialisierung aufgerufen.
     *
     * @param view Die LobbyView-Instanz
     */
    public void setView(LobbyView view) {
        this.view = view;
    }

    /**
     * Wird aufgerufen, nachdem die UI vollstaendig initialisiert ist.
     * Laedt die Raumliste und die Bestenliste vom Server.
     */
    public void onViewReady() {
        loadRoomsFromServer();   // Raeume vom Server laden
        loadTop10();             // Bestenliste laden
    }

    /**
     * Geht zurueck zum Login-Bildschirm.
     * Schliesst die Lobby.
     */
    public void goBack() {
        System.out.println("Zurueck zum Login...");
        if (view != null) {
            Stage stage = view.getStage();
            stage.close();
        }
    }

    /**
     * Meldet den aktuellen Spieler ab.
     */
    public void logout() {
        System.out.println("Abmelden...");
    }

    /**
     * Oeffnet einen Dialog zum Erstellen eines neuen Spielraums.
     * Enthaelt Felder fuer:
     * - Raumname (Pflicht)
     * - Passwort (optional)
     * - Maximale Spielerzahl (2-5)
     * - Timer (15s, 30s, 60s, unbegrenzt)
     */
    public void createRoom() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Neuen Spielraum erstellen");
        dialog.setHeaderText("Raumdetails eingeben");

        ButtonType erstellenBtn = new ButtonType("Erstellen", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(erstellenBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField raumNameField = new TextField();
        raumNameField.setPromptText("z.B. Sushi Masters");

        PasswordField passwortField = new PasswordField();
        passwortField.setPromptText("Optional (leer = oeffentlich)");

        ComboBox<Integer> spielerCombo = new ComboBox<>();
        spielerCombo.getItems().addAll(2, 3, 4, 5);
        spielerCombo.setValue(4);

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

        grid.add(new Label("Raumname:*"), 0, 0);
        grid.add(raumNameField, 1, 0);
        grid.add(new Label("Passwort:"), 0, 1);
        grid.add(passwortField, 1, 1);
        grid.add(new Label("Max. Spieler:"), 0, 2);
        grid.add(spielerCombo, 1, 2);
        grid.add(new Label("Timer (Sekunden):"), 0, 3);
        grid.add(timerCombo, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(erstellenBtn);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (raumNameField.getText().trim().isEmpty()) {
                view.showError("Bitte geben Sie einen Raumnamen ein!");
                event.consume();
            }
        });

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
     * @param passwort Optionales Passwort (leer = oeffentlich)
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
                    if (neuerRaum != null && neuerRaum.name() != null) {
                        view.showInfo("Raum '" + neuerRaum.name() + "' wurde erfolgreich erstellt!");
                        loadRoomsFromServer();
                    } else {
                        view.showError("Raum konnte nicht erstellt werden!");
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.showError("Fehler beim Erstellen des Raums: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Loescht einen Spielraum.
     * Nur der Host kann den Raum loeschen.
     *
     * @param raumName Der Name des zu loeschenden Raums
     */
    public void deleteRoom(String raumName) {
        System.out.println("Loesche Raum: " + raumName);

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Raum loeschen");
        confirmDialog.setHeaderText("Raum '" + raumName + "' loeschen?");
        confirmDialog.setContentText("Diese Aktion kann nicht rueckgaengig gemacht werden.");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            sendDeleteRoomRequest(raumName);
        }
    }

    /**
     * Sendet die Anfrage zum Loeschen eines Raums an den Server.
     *
     * @param raumName Der Name des zu loeschenden Raums
     */
    private void sendDeleteRoomRequest(String raumName) {
        DeleteRoomDTO dto = new DeleteRoomDTO(raumName, aktuellerSpieler.benutzername());
        String jsonRequest = Json.toJson(dto);

        new Thread(() -> {
            try {
                String response = verbindung.post("/rooms/delete", jsonRequest);
                System.out.println("DeleteRoom Antwort: " + response);

                Platform.runLater(() -> {
                    view.showInfo("Raum '" + raumName + "' wurde geloescht!");
                    loadRoomsFromServer();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.showError("Fehler beim Loeschen des Raums: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Startet das Spiel in einem Raum.
     * Nur der Host kann das Spiel starten.
     *
     * @param raumName Der Name des Raums
     */
    public void startGame(String raumName) {
        System.out.println("Starte Spiel in Raum: " + raumName);

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Spiel starten");
        confirmDialog.setHeaderText("Spiel in Raum '" + raumName + "' starten?");
        confirmDialog.setContentText("Alle Spieler muessen bereit sein. Das Spiel kann nicht abgebrochen werden.");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            sendStartGameRequest(raumName);
        }
    }

    /**
     * Sendet die Anfrage zum Starten eines Spiels an den Server.
     *
     * @param raumName Der Name des Raums
     */
    private void sendStartGameRequest(String raumName) {
        StartGameDTO dto = new StartGameDTO(raumName, aktuellerSpieler.benutzername());
        String jsonRequest = Json.toJson(dto);

        new Thread(() -> {
            try {
                String response = verbindung.post("/rooms/start", jsonRequest);
                System.out.println("StartGame Antwort: " + response);

                Platform.runLater(() -> {
                    view.showInfo("Spiel in Raum '" + raumName + "' wird gestartet!");
                    // TODO: Spielansicht oeffnen
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.showError("Fehler beim Starten des Spiels: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Laedt die Liste der verfuegbaren Raeume vom Server.
     */
    public void loadRoomsFromServer() {
        new Thread(() -> {
            try {
                String response = verbindung.get("/rooms/list");
                System.out.println("Raeume vom Server: " + response);

                if (response == null || response.isEmpty() || response.trim().isEmpty()) {
                    System.out.println("Keine Raeume vom Server empfangen");
                    Platform.runLater(() -> {
                        if (view != null) {
                            view.clearRooms();
                        }
                    });
                    return;
                }

                List<SpielRaumDTO> raeume = Json.fromJsonArray(response, SpielRaumDTO.class);

                if (raeume == null) {
                    System.out.println("Konnte Raeume nicht parsen");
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
                System.err.println("Fehler beim Laden der Raeume: " + e.getMessage());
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
     * @param raeume Liste der Raeume vom Server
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

            boolean isHost = raum.host() != null &&
                    raum.host().benutzername() != null &&
                    raum.host().benutzername().equals(aktuellerSpieler.benutzername());

            view.addRoomCard(
                    raum.name(),
                    hostName,
                    aktuelleSpieler,
                    raum.maxSpieler(),
                    status,
                    hasPassword,
                    isHost,
                    raum.spielerList()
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

        // Passwort-Dialog fuer private Raeume (optional)
        String passwort = "";
        sendJoinRoomRequest(roomName, passwort);
    }

    /**
     * Sendet die Anfrage zum Beitreten zu einem Raum an den Server.
     * Nach erfolgreichem Beitreten wird der Warteraum geoeffnet.
     *
     * @param raumName Name des Raums
     * @param passwort Passwort (fuer private Raeume)
     */
    private void sendJoinRoomRequest(String raumName, String passwort) {
        JoinRoomDTO dto = new JoinRoomDTO(raumName, aktuellerSpieler.benutzername(), passwort);
        String jsonRequest = Json.toJson(dto);

        new Thread(() -> {
            try {
                String response = verbindung.post("/rooms/join", jsonRequest);
                System.out.println("JoinRoom Antwort: " + response);

                Platform.runLater(() -> {
                    view.showInfo("Du bist dem Raum '" + raumName + "' beigetreten!");

                    // Pruefen ob der Spieler der Host ist
                    boolean isHost = false;
                    try {
                        // Raumdetails laden um Host-Status zu pruefen
                        String raumListeResponse = verbindung.get("/rooms/list");
                        List<SpielRaumDTO> raeume = Json.fromJsonArray(raumListeResponse, SpielRaumDTO.class);
                        for (SpielRaumDTO raum : raeume) {
                            if (raum.name().equals(raumName) && raum.host() != null) {
                                isHost = raum.host().benutzername().equals(aktuellerSpieler.benutzername());
                                break;
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Fehler beim Pruefen des Host-Status: " + e.getMessage());
                    }

                    // Warteraum oeffnen
                    WarteraumController warteraumController = null;
                    warteraumController = new WarteraumController(
                            verbindung, aktuellerSpieler, raumName, isHost, lobbyService , session
                    );
                    Stage warteraumStage = new Stage();
                    WarteraumView warteraumView = new WarteraumView(warteraumStage, warteraumController);
                    warteraumController.startPolling();
                    warteraumView.show();

                    // Lobby schliessen
                    Stage lobbyStage = view.getStage();
                    if (lobbyStage != null) {
                        lobbyStage.close();
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.showError("Fehler beim Beitreten: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Laedt die Top 10 Bestenliste vom Server.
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
                    medal = "Gold: ";
                    break;
                case 1:
                    medal = "Silber: ";
                    break;
                case 2:
                    medal = "Bronze: ";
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
     * Laedt Testdaten fuer die Top 10 (Fallback wenn Server nicht erreichbar).
     */
    private void loadTestDataTop10() {
        List<String> rankings = List.of(
                "Gold: Wasabi_King - 2450 Siege",
                "Silber: Chef_Takeshi - 2380 Siege",
                "Bronze: Sushi_Master - 2210 Siege",
                "4. Makii_Roll - 2100 Siege",
                "5. Tempura_Lover - 1980 Siege"
        );
        view.updateTop10(rankings);
    }

    /**
     * Laedt Testdaten fuer die Lobby-Anzeige (Fallback wenn Server nicht erreichbar).
     */
    private void loadTestData() {
        if (view == null) return;

        view.addRoomCard("Sushi Masters", "Chef_Takeshi", 2, 4, "offen", false, false, null);
        view.addRoomCard("Beginner's Table", "Noob_Ninja", 4, 5, "voll", false, false, null);
        view.addRoomCard("Pro League", "Wasabi_King", 3, 5, "im spiel", false, false, null);
        view.addRoomCard("Chef_Takeshi", "Makii_Roll", 1, 4, "offen", true, false, null);
        view.addRoomCard("Tempura Palace", "TempuraMaster", 2, 3, "offen", false, false, null);
        view.addRoomCard("Sashimi House", "SashimiChef", 5, 5, "voll", true, false, null);
    }
}