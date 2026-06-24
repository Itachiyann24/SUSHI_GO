package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.stage.Stage;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.gui.SpielView;
import org.sushi.client.gui.WarteraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.GameStatusDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.util.Json;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller fuer den Warteraum.
 * Verwaltet die Anzeige der Spieler, Bots und den Spielstart.
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class WarteraumController {

    private final ClientVerbindung verbindung;
    private final SpielerDTO aktuellerSpieler;
    private final String raumName;
    private WarteraumView view;
    private boolean isHost;
    private final ClientSession session;
    private final LobbyService lobbyService;
    private Thread pollingThread;
    private volatile boolean running = true;

    public WarteraumController(ClientVerbindung verbindung, SpielerDTO spieler, String raumName,
                               boolean isHost, LobbyService lobbyService, ClientSession session) {
        this.verbindung = verbindung;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.isHost = isHost;
        this.lobbyService = lobbyService;
        this.session = session;
    }

    public void setView(WarteraumView view) {
        this.view = view;
    }

    // ============================================================
    // BOT-METHODEN
    // ============================================================

    /**
     * Fuegt einen Bot zum Raum hinzu.
     */
    public void addBot(String botType) {
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) view.showError("Nur der Host kann Bots hinzufuegen!");
            });
            return;
        }

        System.out.println("Fuege Bot hinzu (Typ: " + botType + ") im Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = String.format(
                    "{\"raumName\":\"%s\", \"host\":\"%s\", \"botType\":\"%s\"}",
                    raumName,
                    aktuellerSpieler.benutzername(),
                    botType
                );

                String response = verbindung.post("/rooms/addBot", jsonRequest);
                System.out.println("AddBot Antwort: " + response);

                Platform.runLater(() -> {
                    if (view != null) {
                        view.showInfo("Bot wurde hinzugefuegt!");
                    }
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    if (view != null) {
                        view.showError("Fehler beim Hinzufuegen des Bots: " + e.getMessage());
                    }
                });
            }
        }).start();
    }

    /**
     * Entfernt einen Bot aus dem Raum.
     */
    public void removeBot(String botName) {
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) view.showError("Nur der Host kann Bots entfernen!");
            });
            return;
        }

        System.out.println("Entferne Bot: " + botName + " aus Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = String.format(
                    "{\"raumName\":\"%s\", \"host\":\"%s\", \"botName\":\"%s\"}",
                    raumName,
                    aktuellerSpieler.benutzername(),
                    botName
                );

                String response = verbindung.post("/rooms/removeBot", jsonRequest);
                System.out.println("RemoveBot Antwort: " + response);

                Platform.runLater(() -> {
                    if (view != null) {
                        view.showInfo("Bot " + botName + " wurde entfernt!");
                    }
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    if (view != null) {
                        view.showError("Fehler beim Entfernen des Bots: " + e.getMessage());
                    }
                });
            }
        }).start();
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
                    System.err.println("Room Polling Fehler: " + e.getMessage());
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
        Thread statusThread = new Thread(() -> {
            while (running) {
                try {
                    String response = verbindung.get("/spiel/status?raumName=" + raumName);
                    GameStatusDTO status = Json.fromJson(response, GameStatusDTO.class);

                    if (status != null && status.aktiv()) {
                        Platform.runLater(this::openSpielView);
                        running = false;
                        break;
                    }
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    System.err.println("Game-Status-Polling Fehler: " + e.getMessage());
                }
            }
        });
        statusThread.setDaemon(true);
        statusThread.start();
    }

    // ============================================================
    // SPIEL-START & VERLASSEN
    // ============================================================

    private void openSpielView() {
        if (view != null) {
            SpielView spielView = new SpielView(
                new Stage(),
                verbindung,
                session,
                aktuellerSpieler,
                raumName
            );
            spielView.show();
            view.close();
        }
    }

    public void startGame() {
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) view.showError("Nur der Host kann das Spiel starten!");
            });
            return;
        }

        System.out.println("Starte Spiel in Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = String.format(
                    "{\"raumName\":\"%s\", \"host\":\"%s\"}",
                    raumName,
                    aktuellerSpieler.benutzername()
                );
                String response = verbindung.post("/rooms/start", jsonRequest);
                System.out.println("StartGame Antwort: " + response);

                Platform.runLater(() -> {
                    if (view != null) {
                        view.showInfo("Spiel wird gestartet!");
                        openSpielView();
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

    public void leaveRoom() {
        System.out.println("Verlasse Raum: " + raumName);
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
    }

    public void onStop() {
        stopPolling();
    }

    public boolean isHost() {
        return isHost;
    }
}
