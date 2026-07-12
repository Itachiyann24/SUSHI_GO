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
 * Verantwortlich fuer die Anzeige der Spielerliste und den Start des Spiels.
 *
 * Nach dem Start des Spiels wird die SpielView geoeffnet.
 *
 * @author SEP Gruppe 06
 * @version 3.0 - Mit SpielView statt SpielRaumView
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

    /** Flag pour éviter la double ouverture de SpielView */
    private boolean spielViewOpened = false;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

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
        System.out.println("📌 Spieler: " + spieler.benutzername());
        System.out.println("📌 Raum: " + raumName);
        System.out.println("📌 isHost: " + isHost);
    }

    // ============================================================
    // SETTER
    // ============================================================

    public void setView(WarteraumView view) {
        this.view = view;
    }

    // ============================================================
    // POLLING
    // ============================================================

    public void startPolling() {
        startRoomPolling();
        startGameStatusPolling();
    }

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
                    System.err.println("❌ [Warteraum] Room Polling Fehler: " + e.getMessage());
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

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

    private void startGameStatusPolling() {
        statusThread = new Thread(() -> {
            while (running) {
                try {
                    String url = "/spiel/status?raumName=" + raumName;
                    String response = verbindung.get(url);
                    System.out.println("📊 [Warteraum] GameStatus Polling Response: " + response);

                    if (response != null && !response.isEmpty()) {
                        try {
                            SpielStatusDTO status = Json.fromJson(response, SpielStatusDTO.class);
                            if (status != null) {
                                String stat = status.status();
                                System.out.println("📊 [Warteraum] Status reçu: " + stat);

                                if (!"NO_GAME".equals(stat) && stat != null && !spielViewOpened) {
                                    if ("WAITING".equals(stat) || "REVEAL".equals(stat) ||
                                            "NEW_ROUND".equals(stat) || "GAME_END".equals(stat)) {

                                        System.out.println("🎮 [Warteraum] Spiel erkannt! Oeffne SpielView...");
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
                                System.out.println("🎮 [Warteraum] Spiel erkannt! Oeffne SpielView...");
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
                    System.out.println("📊 [Warteraum] Game-Status-Polling gestoppt");
                    break;
                } catch (Exception e) {
                    System.err.println("❌ [Warteraum] Game-Status-Polling Fehler: " + e.getMessage());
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
     * Mit erweiterten Debug-Logs.
     */
    private void openSpielView() {
        System.out.println("🎮 [Warteraum] openSpielView() AUFGERUFEN !!!");
        System.out.println("📌 [Warteraum] spielViewOpened = " + spielViewOpened);
        System.out.println("📌 [Warteraum] view = " + (view != null ? "non null" : "NULL"));
        System.out.println("📌 [Warteraum] aktuellerSpieler = " + (aktuellerSpieler != null ? aktuellerSpieler.benutzername() : "NULL"));
        System.out.println("📌 [Warteraum] raumName = " + raumName);

        if (spielViewOpened) {
            System.out.println("⚠️ [Warteraum] SpielView bereits geoeffnet, Abbruch...");
            return;
        }

        if (view == null) {
            System.err.println("❌ [Warteraum] view ist null, impossible d'ouvrir SpielView");
            return;
        }

        System.out.println("✅ [Warteraum] Oeffne SpielView fuer: " + aktuellerSpieler.benutzername());
        spielViewOpened = true;

        // Fermer le Warteraum
        Stage warteraumStage = view.getStage();
        if (warteraumStage != null) {
            System.out.println("📌 [Warteraum] Schliesse Warteraum...");
            warteraumStage.close();
        } else {
            System.err.println("⚠️ [Warteraum] warteraumStage ist null, impossible de fermer");
        }

        System.out.println("📌 [Warteraum] Oeffne SpielView...");

        // ✅ CRÉER SpielView AU LIEU DE SpielRaumView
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
        System.out.println("✅ [Warteraum] SpielView erfolgreich geoeffnet !");
    }

    // ============================================================
    // SPIEL STARTEN
    // ============================================================

    public void startGame() {
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) {
                    view.showError("Nur der Host kann das Spiel starten!");
                }
            });
            return;
        }

        System.out.println("🎮 [Warteraum] Starte Spiel in Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = "{\"raumName\":\"" + raumName + "\", \"host\":\"" + aktuellerSpieler.benutzername() + "\"}";
                String response = verbindung.post("/rooms/start", jsonRequest);
                System.out.println("📊 [Warteraum] StartGame Antwort: " + response);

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

    public void leaveRoom() {
        System.out.println("🚪 [Warteraum] Verlasse Raum: " + raumName);
        stopPolling();
        Platform.runLater(() -> {
            if (view != null) {
                view.close();
                LobbyController lobbyController = new LobbyController(
                        verbindung,
                        aktuellerSpieler,
                        lobbyService,
                        session
                );
                Stage lobbyStage = new Stage();
                LobbyView lobbyView = new LobbyView(lobbyStage, aktuellerSpieler, lobbyController);
                lobbyController.loadRoomsFromServer();
                lobbyStage.show();
            }
        });
    }

    // ============================================================
    // POLLING-STEUERUNG
    // ============================================================

    public void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
        if (statusThread != null) {
            statusThread.interrupt();
        }
    }

    public void onStop() {
        stopPolling();
    }

    public boolean isHost() {
        return isHost;
    }

    // ============================================================
    // BOT-VERWALTUNG
    // ============================================================

    public void addBot(String botType) {
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) view.showError("Nur der Host kann Bots hinzufuegen!");
            });
            return;
        }

        System.out.println("🤖 [Warteraum] Fuege Bot hinzu (Typ: " + botType + ") im Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = String.format(
                        "{\"raumName\":\"%s\", \"host\":\"%s\", \"botType\":\"%s\"}",
                        raumName,
                        aktuellerSpieler.benutzername(),
                        botType
                );
                String response = verbindung.post("/rooms/addBot", jsonRequest);
                System.out.println("📊 [Warteraum] AddBot Antwort: " + response);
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

    public void removeBot(String botName) {
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) view.showError("Nur der Host kann Bots entfernen!");
            });
            return;
        }

        System.out.println("🗑️ [Warteraum] Entferne Bot: " + botName + " aus Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = String.format(
                        "{\"raumName\":\"%s\", \"host\":\"%s\", \"botName\":\"%s\"}",
                        raumName,
                        aktuellerSpieler.benutzername(),
                        botName
                );
                String response = verbindung.post("/rooms/removeBot", jsonRequest);
                System.out.println("📊 [Warteraum] RemoveBot Antwort: " + response);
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