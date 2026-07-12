package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.sushi.client.event.ChatListener;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.controller.VorraumController;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.gui.WarteraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.*;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
 * - Raum löschen (nur Host)
 * - Spiel starten (nur Host)
 * - Bestenliste laden
 * - Raumliste laden
 * - Chat-Nachrichten senden und empfangen
 *
 * @author SEP Gruppe 06
 * @version 3.0 - Mit Chat-Funktionalität
 * @see LobbyView
 * @see ClientVerbindung
 */
public class LobbyController implements ChatListener {

    // ============================================================
    // KONSTANTEN
    // ============================================================

    private static final DateTimeFormatter CHAT_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    // ============================================================
    // FELDER
    // ============================================================

    /** Die HTTP-Verbindung zum Server für API-Aufrufe */
    private final ClientVerbindung verbindung;

    /** Der aktuell eingeloggte Spieler (DTO mit Benutzername und Status) */
    private final SpielerDTO aktuellerSpieler;

    /** Die zugehörige View-Instanz für UI-Updates */
    private LobbyView view;

    /** {@link org.sushi.server.service.LobbyService} LobbyService*/
    private final LobbyService lobbyService;

    /** Ein Objekt Session wird übergeben */
    private final ClientSession session;

    /**  NEU: Chat-Client-Service für die Kommunikation */
    private final ChatClientService chatClientService;

    /**  NEU: Raumname für den Chat (Lobby-Chat) */
    private static final String LOBBY_CHAT_ROOM = "lobby";

    /**  NEU: Polling-Thread für Chat-Nachrichten */
    private Thread chatPollingThread;
    private volatile boolean running = true;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    /**
     * Konstruktor für den LobbyController.
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param spieler Der eingeloggte Spieler (DTO)
     * @param lobbyService Der LobbyService
     * @param session Die ClientSession
     */
    public LobbyController(ClientVerbindung verbindung, SpielerDTO spieler,
                           LobbyService lobbyService, ClientSession session) {
        this.verbindung = verbindung;
        this.aktuellerSpieler = spieler;
        this.lobbyService = lobbyService;
        this.session = session;

        // NEU: ChatClientService initialisieren
        this.chatClientService = new ChatClientService(verbindung, LOBBY_CHAT_ROOM);
        this.chatClientService.setListener(this);

        //  NEU: Chat-Polling starten
        startChatPolling();

        System.out.println("LobbyController initialisiert für Spieler: " + spieler.benutzername());
    }

    // ============================================================
    // VIEW-SETZER
    // ============================================================

    /**
     * Setzt die View-Referenz für diesen Controller.
     * Wird von der LobbyView nach ihrer Initialisierung aufgerufen.
     *
     * @param view Die LobbyView-Instanz
     */
    public void setView(LobbyView view) {
        this.view = view;
        if (view != null) {
            // System-Nachricht im Chat anzeigen
            view.addSystemMessage("Willkommen in der Lobby, " + aktuellerSpieler.benutzername() + "!");
            view.addSystemMessage("Hier kannst du Räume erstellen oder beitreten.");
        }
    }

    // ============================================================
    // VIEW-READY
    // ============================================================

    /**
     * Wird aufgerufen, nachdem die UI vollständig initialisiert ist.
     * Lädt die Raumliste und die Bestenliste vom Server.
     */
    public void onViewReady() {
        loadRoomsFromServer();   // Räume vom Server laden
        loadTop10();             // Bestenliste laden
    }

    // ============================================================
    // NAVIGATION
    // ============================================================

    /**
     * Geht zurück zum Login-Bildschirm.
     * Schließt die Lobby.
     */
    public void goBack() {
        System.out.println("Zurück zum Login...");
        stopChatPolling();
        if (view != null) {
            Stage stage = view.getStage();
            // Zurück zum Vorraum (Login)
            VorraumView vorraumView = new VorraumView(stage);
            new VorraumController(vorraumView, verbindung, null, new org.sushi.client.event.ClientEventBus());
            vorraumView.show();
        }
    }

    /**
     * Meldet den aktuellen Spieler ab.
     */
    public void logout() {
        System.out.println("Abmelden...");
        stopChatPolling();
        
        // Server benachrichtigen
        if (verbindung != null && aktuellerSpieler != null) {
            new Thread(() -> {
                try {
                    String logoutJson = String.format("{\"benutzername\":\"%s\"}", aktuellerSpieler.benutzername());
                    verbindung.post("/auth/logout", logoutJson);
                } catch (Exception e) {
                    System.err.println("Fehler beim Logout-Request: " + e.getMessage());
                }
            }).start();
        }

        if (view != null) {
            Stage stage = view.getStage();
            // Zurück zum Vorraum (Login)
            VorraumView vorraumView = new VorraumView(stage);
            new VorraumController(vorraumView, verbindung, null, new org.sushi.client.event.ClientEventBus());
            vorraumView.show();
        }
    }

    // ============================================================
    // RAUM-VERWALTUNG
    // ============================================================

    /**
     * Öffnet einen Dialog zum Erstellen eines neuen Spielraums.
     * Enthält Felder für:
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
        passwortField.setPromptText("Optional (leer = öffentlich)");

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
                        view.addSystemMessage("Raum '" + neuerRaum.name() + "' wurde von " +
                                aktuellerSpieler.benutzername() + " erstellt!");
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
     * Tritt einem bestehenden Spielraum bei.
     */
    public void joinRoom(String roomName) {
        System.out.println("Beitreten zu: " + roomName);

        // Passwort-Dialog für private Räume (optional)
        String passwort = "";
        sendJoinRoomRequest(roomName, passwort);
    }

    /**
     * Sendet die Anfrage zum Beitreten zu einem Raum an den Server.
     * Nach erfolgreichem Beitreten wird der Warteraum geöffnet.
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
                    view.addSystemMessage(aktuellerSpieler.benutzername() + " ist dem Raum '" +
                            raumName + "' beigetreten.");

                    // Prüfen ob der Spieler der Host ist
                    boolean isHost = false;
                    try {
                        String raumListeResponse = verbindung.get("/rooms/list");
                        List<SpielRaumDTO> raeume = Json.fromJsonArray(raumListeResponse, SpielRaumDTO.class);
                        for (SpielRaumDTO raum : raeume) {
                            if (raum.name().equals(raumName) && raum.host() != null) {
                                isHost = raum.host().benutzername().equals(aktuellerSpieler.benutzername());
                                break;
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Fehler beim Prüfen des Host-Status: " + e.getMessage());
                    }

                    // Warteraum öffnen
                    WarteraumController warteraumController = new WarteraumController(
                            verbindung, aktuellerSpieler, raumName, isHost, lobbyService, session
                    );
                    Stage warteraumStage = new Stage();
                    WarteraumView warteraumView = new WarteraumView(warteraumStage, warteraumController);
                    warteraumController.startPolling();
                    warteraumView.show();

                    // Lobby schließen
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
     * Löscht einen Spielraum.
     * Nur der Host kann den Raum löschen.
     */
    public void deleteRoom(String raumName) {
        System.out.println("Lösche Raum: " + raumName);

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Raum löschen");
        confirmDialog.setHeaderText("Raum '" + raumName + "' löschen?");
        confirmDialog.setContentText("Diese Aktion kann nicht rückgängig gemacht werden.");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            sendDeleteRoomRequest(raumName);
        }
    }

    /**
     * Sendet die Anfrage zum Löschen eines Raums an den Server.
     */
    private void sendDeleteRoomRequest(String raumName) {
        DeleteRoomDTO dto = new DeleteRoomDTO(raumName, aktuellerSpieler.benutzername());
        String jsonRequest = Json.toJson(dto);

        new Thread(() -> {
            try {
                String response = verbindung.post("/rooms/delete", jsonRequest);
                System.out.println("DeleteRoom Antwort: " + response);

                Platform.runLater(() -> {
                    view.showInfo("Raum '" + raumName + "' wurde gelöscht!");
                    view.addSystemMessage("Raum '" + raumName + "' wurde gelöscht.");
                    loadRoomsFromServer();
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.showError("Fehler beim Löschen des Raums: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Startet das Spiel in einem Raum.
     * Nur der Host kann das Spiel starten.
     */
    public void startGame(String raumName) {
        System.out.println("Starte Spiel in Raum: " + raumName);

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Spiel starten");
        confirmDialog.setHeaderText("Spiel in Raum '" + raumName + "' starten?");
        confirmDialog.setContentText("Alle Spieler müssen bereit sein. Das Spiel kann nicht abgebrochen werden.");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            sendStartGameRequest(raumName);
        }
    }

    /**
     * Sendet die Anfrage zum Starten eines Spiels an den Server.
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
                    view.addSystemMessage("Spiel in Raum '" + raumName + "' wurde gestartet!");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.showError("Fehler beim Starten des Spiels: " + e.getMessage());
                });
            }
        }).start();
    }

    // ============================================================
    // RAUM-LISTE LADEN
    // ============================================================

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
     * Lädt Testdaten für die Lobby-Anzeige (Fallback wenn Server nicht erreichbar).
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

    // ============================================================
    // BESTENLISTE
    // ============================================================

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
     */
    private void updateTop10Display(List<BestSpieler> top10) {
        if (top10 == null) {
            loadTestDataTop10();
            return;
        }

        List<String> rankings = new ArrayList<>();

        for (int i = 0; i < top10.size(); i++) {
            BestSpieler spieler = top10.get(i);
            String medal = (i + 1) + ". ";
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
                "1. Wasabi_King - 2450 Siege",
                "2. Chef_Takeshi - 2380 Siege",
                "3. Sushi_Master - 2210 Siege",
                "4. Makii_Roll - 2100 Siege",
                "5. Tempura_Lover - 1980 Siege"
        );
        view.updateTop10(rankings);
    }

    // ============================================================
    //  CHAT-METHODEN
    // ============================================================

    /**
     * Startet das Chat-Polling für den Lobby-Chat.
     */
    private void startChatPolling() {
        chatPollingThread = new Thread(() -> {
            while (running && !Thread.currentThread().isInterrupted()) {
                try {
                    if (chatClientService != null) {
                        Platform.runLater(() -> chatClientService.fetchLastMessage());
                    }
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println(" Chat-Polling Fehler: " + e.getMessage());
                }
            }
        });
        chatPollingThread.setDaemon(true);
        chatPollingThread.start();
        System.out.println("Chat-Polling gestartet für Lobby");
    }

    /**
     * Stoppt das Chat-Polling.
     */
    public void stopChatPolling() {
        running = false;
        if (chatPollingThread != null) {
            chatPollingThread.interrupt();
            try {
                chatPollingThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("Chat-Polling gestoppt");
    }

    /**
     * Sendet eine Chat-Nachricht an den Server.
     *
     * @param text Der Nachrichtentext
     */
    public void sendChatMessage(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }

        // Nachricht in der UI anzeigen (lokal)
        if (view != null) {
            view.addChatMessage(aktuellerSpieler.benutzername(), text);
        }

        // Nachricht an Server senden
        if (chatClientService != null) {
            LocalDateTime now = LocalDateTime.now();
            Message msg = new Message(
                    aktuellerSpieler.benutzername(),
                    text,
                    now,
                    LOBBY_CHAT_ROOM
            );
            chatClientService.sendMessage(msg);
            System.out.println(" [Chat] " + aktuellerSpieler.benutzername() + ": " + text);
        }
    }

    /**
     * Wird aufgerufen, wenn eine Chat-Nachricht vom Server empfangen wird.
     *
     * @param msg Die empfangene Nachricht
     */
    @Override
    public void onChatMessageReceived(Message msg) {
        if (view == null || msg == null) {
            return;
        }

        // Nur Nachrichten aus der Lobby anzeigen
        if (!LOBBY_CHAT_ROOM.equals(msg.getRaumName())) {
            return;
        }

        // Eigene Nachrichten nicht doppelt anzeigen
        if (msg.getSender().equals(aktuellerSpieler.benutzername())) {
            return;
        }

        Platform.runLater(() -> {
            view.addChatMessage(msg.getSender(), msg.getText());
        });
    }

    /**
     * Aktualisiert die Anzahl der online Benutzer im Chat.
     *
     * @param count Die Anzahl der online Benutzer
     */
    public void updateUserCount(int count) {
        if (view != null) {
            view.updateUserCount(count);
        }
    }

    // ============================================================
    // LEBENSZYKLUS
    // ============================================================

    /**
     * Wird aufgerufen, wenn der Controller nicht mehr benötigt wird.
     * Stoppt alle Threads.
     */
    public void shutdown() {
        stopChatPolling();
        System.out.println(" LobbyController heruntergefahren");
    }

    // ============================================================
    // GETTER
    // ============================================================

    public SpielerDTO getAktuellerSpieler() {
        return aktuellerSpieler;
    }

    public ClientSession getSession() {
        return session;
    }

    public ChatClientService getChatClientService() {
        return chatClientService;
    }
}