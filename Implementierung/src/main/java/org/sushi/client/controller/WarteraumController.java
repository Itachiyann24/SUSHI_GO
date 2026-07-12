package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.stage.Stage;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.gui.SpielView;
import org.sushi.client.gui.WarteraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.util.Json;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller fuer den Warteraum.
 * <p>
 * Diese Klasse ist verantwortlich fuer die Verwaltung des Warteraums,
 * in dem Spieler auf den Spielbeginn warten. Sie zeigt die Spielerliste an,
 * ermoeglicht dem Host das Starten des Spiels und das Hinzufuegen/Entfernen
 * von Bots.
 * </p>
 * <p>
 * Nach dem Start des Spiels wird die SpielView geoeffnet.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 3.0 - Mit SpielView statt SpielRaumView
 * @see WarteraumView
 * @see SpielView
 * @see LobbyController
 */
public class WarteraumController {

    // ============================================================
    // FELDER
    // ============================================================

    private final ClientVerbindung verbindung;
    private final SpielerDTO aktuellerSpieler;
    private final String raumName;
    private WarteraumView view;
    private boolean isHost;
    private final ClientSession session;
    private final LobbyService lobbyService;
    private Thread pollingThread;
    private Thread statusThread;
    private volatile boolean running = true;

    /** Flag zur Vermeidung der doppelten Oeffnung von SpielView */
    private boolean spielViewOpened = false;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    /**
     * Konstruktor fuer den WarteraumController.
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param spieler Der aktuell eingeloggte Spieler
     * @param raumName Der Name des Spielraums
     * @param isHost Ob der Spieler der Host ist
     * @param lobbyService Der LobbyService fuer die Verwaltung der Lobby
     * @param session Die ClientSession
     */
    public WarteraumController(ClientVerbindung verbindung, SpielerDTO spieler, String raumName,
                               boolean isHost, LobbyService lobbyService, ClientSession session) {
        this.verbindung = verbindung;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.isHost = isHost;
        this.lobbyService = lobbyService;
        this.session = session;
        this.spielViewOpened = false;

        System.out.println("=== [Warteraum] WarteraumController INIT ===");
        System.out.println("Spieler: " + spieler.benutzername());
        System.out.println("Raum: " + raumName);
        System.out.println("isHost: " + isHost);
    }

    // ============================================================
    // SETTER
    // ============================================================

    /**
     * Setzt die View-Referenz fuer diesen Controller.
     *
     * @param view Die WarteraumView-Instanz
     */
    public void setView(WarteraumView view) {
        this.view = view;
    }

    // ============================================================
    // POLLING
    // ============================================================

    /**
     * Startet das Polling fuer Raum- und Spielstatus-Updates.
     */
    public void startPolling() {
        startRoomPolling();
        startGameStatusPolling();
    }

    /**
     * Startet das Polling fuer Raumstatus-Updates.
     * <p>
     * Fragt regelmaessig die Raumliste ab und aktualisiert die Anzeige.
     * </p>
     */
    private void startRoomPolling() {
        pollingThread = new Thread(() -> {
            while (running) {
                try {
                    String response = verbindung.get("/rooms/list");
                    if (response != null && !response.isEmpty()) {
                        List<SpielRaumDTO> raeume = Json.fromJsonArray(response, SpielRaumDTO.class);
                        if (raeume != null) {
                            for (SpielRaumDTO raum : raeume) {
                                if (raum.name().equals(raumName)) {
                                    updateRoomUI(raum);
                                    break;
                                }
                            }
                        }
                    }
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    System.err.println("[Warteraum] Room Polling Fehler: " + e.getMessage());
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

    /**
     * Aktualisiert die Warteraum-UI mit den Daten des Spielraums.
     *
     * @param raum Der Spielraum mit aktuellen Daten
     */
    private void updateRoomUI(SpielRaumDTO raum) {
        int currentPlayers = raum.spielerList() != null ? raum.spielerList().size() : 0;
        int maxPlayers = raum.maxSpieler();

        if (raum.host() != null) {
            isHost = raum.host().benutzername().equals(aktuellerSpieler.benutzername());
        }

        List<String> spielerNamen = new ArrayList<>();
        if (raum.spielerList() != null) {
            for (SpielerDTO spieler : raum.spielerList()) {
                String name = spieler.benutzername();
                if (raum.host() != null && raum.host().benutzername().equals(name)) {
                    name = name + " (Host)";
                }
                spielerNamen.add(name);
            }
        }

        final int finalCurrentPlayers = currentPlayers;
        final int finalMaxPlayers = maxPlayers;
        final List<String> finalSpielerNamen = spielerNamen;
        final boolean finalIsHost = isHost;
        final String roomInfo = "ID: " + String.format("%04X", raum.name().hashCode() & 0xFFFF);

        Platform.runLater(() -> {
            if (view != null) {
                view.setRoomInfo(raumName, finalCurrentPlayers, finalMaxPlayers);
                view.setRoomDetailedInfo(roomInfo);
                view.updateSpielerListe(finalSpielerNamen);
                view.setStartButtonEnabled(finalIsHost && finalCurrentPlayers >= 2);
                if (view.getAddBotButton() != null) {
                    view.getAddBotButton().setDisable(!finalIsHost || finalCurrentPlayers >= finalMaxPlayers);
                }
            }
        });
    }

    /**
     * Startet das Polling fuer Spielstatus-Updates.
     * <p>
     * Ueberwacht den Spielstatus und oeffnet die SpielView,
     * sobald ein Spiel gestartet wurde.
     * </p>
     */
    private void startGameStatusPolling() {
        statusThread = new Thread(() -> {
            while (running) {
                try {
                    String url = "/spiel/status?raumName=" + raumName;
                    String response = verbindung.get(url);
                    System.out.println("[Warteraum] GameStatus Polling Response: " + response);

                    if (response != null && !response.isEmpty()) {
                        try {
                            SpielStatusDTO status = Json.fromJson(response, SpielStatusDTO.class);
                            if (status != null) {
                                String stat = status.status();
                                System.out.println("[Warteraum] Status empfangen: " + stat);

                                if (!"NO_GAME".equals(stat) && stat != null && !spielViewOpened) {
                                    if ("WAITING".equals(stat) || "REVEAL".equals(stat) ||
                                            "NEW_ROUND".equals(stat) || "GAME_END".equals(stat)) {

                                        System.out.println("[Warteraum] Spiel erkannt! Oeffne SpielView...");
                                        Platform.runLater(() -> {
                                            openSpielView();
                                        });
                                        running = false;
                                        break;
                                    }
                                }
                            }
                        } catch (Exception e) {
                            if (!spielViewOpened &&
                                    (response.contains("\"status\":\"WAITING\"") ||
                                            response.contains("\"status\":\"REVEAL\"") ||
                                            response.contains("\"status\":\"NEW_ROUND\"") ||
                                            response.contains("\"status\":\"GAME_END\""))) {
                                System.out.println("[Warteraum] Spiel erkannt! Oeffne SpielView...");
                                Platform.runLater(() -> {
                                    openSpielView();
                                });
                                running = false;
                                break;
                            }
                        }
                    }

                    Thread.sleep(2000);

                } catch (InterruptedException e) {
                    System.out.println("[Warteraum] Game-Status-Polling gestoppt");
                    break;
                } catch (Exception e) {
                    System.err.println("[Warteraum] Game-Status-Polling Fehler: " + e.getMessage());
                }
            }
        });
        statusThread.setDaemon(true);
        statusThread.start();
    }

    // ============================================================
    // OUVRIR SPIELVIEW
    // ============================================================

    /**
     * Oeffnet die SpielView und schliesst den Warteraum.
     * <p>
     * Mit erweiterten Debug-Logs zur Fehlerbehebung.
     * </p>
     */
    private void openSpielView() {
        System.out.println("[Warteraum] openSpielView() AUFGERUFEN!");
        System.out.println("[Warteraum] spielViewOpened = " + spielViewOpened);
        System.out.println("[Warteraum] view = " + (view != null ? "nicht null" : "NULL"));
        System.out.println("[Warteraum] aktuellerSpieler = " + (aktuellerSpieler != null ? aktuellerSpieler.benutzername() : "NULL"));
        System.out.println("[Warteraum] raumName = " + raumName);

        if (spielViewOpened) {
            System.out.println("[Warteraum] SpielView bereits geoeffnet, Abbruch...");
            return;
        }

        if (view == null) {
            System.err.println("[Warteraum] view ist null, kann SpielView nicht oeffnen");
            return;
        }

        System.out.println("[Warteraum] Oeffne SpielView fuer: " + aktuellerSpieler.benutzername());
        spielViewOpened = true;

        // Warteraum schliessen
        Stage warteraumStage = view.getStage();
        if (warteraumStage != null) {
            System.out.println("[Warteraum] Schliesse Warteraum...");
            warteraumStage.close();
        } else {
            System.err.println("[Warteraum] warteraumStage ist null, kann nicht schliessen");
        }

        System.out.println("[Warteraum] Oeffne SpielView...");

        // SpielView erstellen anstelle von SpielRaumView
        ChatClientService chatClientService = new ChatClientService(verbindung, raumName);
        SpielController controller = new SpielController();

        SpielView spielView = new SpielView(
                new Stage(),
                verbindung,
                session,
                aktuellerSpieler,
                raumName,
                controller,
                chatClientService
        );

        spielView.show();
        System.out.println("[Warteraum] SpielView erfolgreich geoeffnet!");
    }

    // ============================================================
    // SPIEL STARTEN
    // ============================================================

    /**
     * Startet das Spiel im Warteraum.
     * <p>
     * Nur der Host kann das Spiel starten. Es wird eine Anfrage
     * an den Server gesendet, um das Spiel zu initialisieren.
     * </p>
     */
    public void startGame() {
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) {
                    view.showError("Nur der Host kann das Spiel starten!");
                }
            });
            return;
        }

        System.out.println("[Warteraum] Starte Spiel in Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = "{\"raumName\":\"" + raumName + "\", \"host\":\"" + aktuellerSpieler.benutzername() + "\"}";
                String response = verbindung.post("/rooms/start", jsonRequest);
                System.out.println("[Warteraum] StartGame Antwort: " + response);

                Platform.runLater(() -> {
                    if (view != null) {
                        view.showInfo("Spiel wird gestartet!");
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    if (view != null) {
                        view.showError("Fehler beim Starten: " + e.getMessage());
                    }
                });
            }
        }).start();
    }

    // ============================================================
    // RAUM VERLASSEN
    // ============================================================

    /**
     * Verlaesst den Warteraum und kehrt zur Lobby zurueck.
     */
    public void leaveRoom() {
        System.out.println("[Warteraum] Verlasse Raum: " + raumName);
        stopPolling();

        // Server benachrichtigen
        new Thread(() -> {
            try {
                String leaveDTO = String.format("{\"raumName\":\"%s\", \"benutzername\":\"%s\"}", raumName, session.getBenutzername());
                verbindung.post("/rooms/leave", leaveDTO);
            } catch (Exception e) {
                System.err.println("[Warteraum] Fehler beim Abmelden vom Server: " + e.getMessage());
            }
        }).start();

        Platform.runLater(() -> {
            if (view != null) {
                Stage stage = view.getStage();
                LobbyController lobbyController = new LobbyController(
                        verbindung,
                        aktuellerSpieler,
                        lobbyService,
                        session
                );
                // View nicht schliessen, sondern Inhalt ersetzen
                new LobbyView(stage, aktuellerSpieler, lobbyController);
                System.out.println("[Warteraum] Zurueck zur Lobby navigiert.");
            }
        });
    }

    // ============================================================
    // POLLING-STEUERUNG
    // ============================================================

    /**
     * Stoppt alle Polling-Threads.
     */
    public void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
        if (statusThread != null) {
            statusThread.interrupt();
        }
    }

    /**
     * Wird aufgerufen, wenn der Controller gestoppt wird.
     */
    public void onStop() {
        stopPolling();
    }

    /**
     * Prueft, ob der aktuelle Spieler der Host ist.
     *
     * @return true, wenn der Spieler der Host ist
     */
    public boolean isHost() {
        return isHost;
    }

    // ============================================================
    // BOT-VERWALTUNG
    // ============================================================

    /**
     * Fuegt einen Bot zum Raum hinzu.
     * <p>
     * Nur der Host kann Bots hinzufuegen.
     * </p>
     *
     * @param botType Der Typ des Bots (z.B. "EASY", "MEDIUM", "HARD")
     */
    public void addBot(String botType) {
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) view.showError("Nur der Host kann Bots hinzufuegen!");
            });
            return;
        }

        System.out.println("[Warteraum] Fuege Bot hinzu (Typ: " + botType + ") im Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = String.format(
                        "{\"raumName\":\"%s\", \"host\":\"%s\", \"botType\":\"%s\"}",
                        raumName,
                        aktuellerSpieler.benutzername(),
                        botType
                );
                String response = verbindung.post("/rooms/addBot", jsonRequest);
                System.out.println("[Warteraum] AddBot Antwort: " + response);
                Platform.runLater(() -> {
                    if (view != null) view.showInfo("Bot wurde hinzugefuegt!");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    if (view != null) view.showError("Fehler beim Hinzufuegen des Bots: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * Entfernt einen Bot aus dem Raum.
     * <p>
     * Nur der Host kann Bots entfernen.
     * </p>
     *
     * @param botName Der Name des zu entfernenden Bots
     */
    public void removeBot(String botName) {
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) view.showError("Nur der Host kann Bots entfernen!");
            });
            return;
        }

        System.out.println("[Warteraum] Entferne Bot: " + botName + " aus Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = String.format(
                        "{\"raumName\":\"%s\", \"host\":\"%s\", \"botName\":\"%s\"}",
                        raumName,
                        aktuellerSpieler.benutzername(),
                        botName
                );
                String response = verbindung.post("/rooms/removeBot", jsonRequest);
                System.out.println("[Warteraum] RemoveBot Antwort: " + response);
                Platform.runLater(() -> {
                    if (view != null) view.showInfo("Bot " + botName + " wurde entfernt!");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    if (view != null) view.showError("Fehler beim Entfernen des Bots: " + e.getMessage());
                });
            }
        }).start();
    }
}