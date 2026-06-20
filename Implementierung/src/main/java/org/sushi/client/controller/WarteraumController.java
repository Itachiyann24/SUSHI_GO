package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.gui.SpielView;
import org.sushi.client.gui.WarteraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.GameStatusDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;
import org.sushi.util.Json;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller für den Warteraum.
 * Verwaltet die Anzeige der Spieler und den Spielstart.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class WarteraumController {

    private final ClientVerbindung verbindung;
    private final SpielerDTO aktuellerSpieler;
    private final String raumName;
    private WarteraumView view;
    private boolean isHost;
    private Thread pollingThread;
    private volatile boolean running = true;
    private final ClientSession session;
    private final LobbyService lobbyService;

    // Konstruktor OHNE Chat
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

    /**
     * Startet das Polling für Raum-Updates.
     * Aktualisiert alle 3 Sekunden die Spielerliste.
     */

    private void openSpielView() {
        if (view != null) {
            SpielView spielView = new SpielView(
                    new javafx.stage.Stage(),
                    verbindung,
                    session,
                    aktuellerSpieler,
                    raumName
            );
            spielView.show();
            view.close();
        }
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
                    System.out.println("Game-Status-Polling gestoppt");
                    break;
                } catch (Exception e) {
                    System.err.println("Game-Status-Polling Fehler: " + e.getMessage());
                }
            }
        });

        statusThread.setDaemon(true);
        statusThread.start();
    }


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
                                                name = "👑 " + name + " (Host)";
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
                                        }
                                    });
                                    break;
                                }
                            }
                        }
                    }

                    Thread.sleep(3000);

                } catch (InterruptedException e) {
                    System.out.println("Room Polling wurde gestoppt");
                    break;
                } catch (Exception e) {
                    if (!e.getMessage().contains("200") && !e.getMessage().contains("empty")) {
                        System.err.println("Room Polling Fehler: " + e.getMessage());
                    }
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

    public void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
    }

    public void onStop() {
        stopPolling();
    }

    public void startGame() {
        System.out.println("Starte Spiel in Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = "{\"raumName\":\"" + raumName + "\", \"host\":\"" + aktuellerSpieler.benutzername() + "\"}";
                String response = verbindung.post("/rooms/start", jsonRequest);
                System.out.println("StartGame Antwort: " + response);

                Platform.runLater(() -> {
                    if (view != null) {
                        view.showInfo("Spiel wird gestartet!");

                        /**
                         * SpielView spielView = new SpielView(
                         *                                 new javafx.stage.Stage(),
                         *                                 verbindung,
                         *                                 session,
                         *                                 aktuellerSpieler,
                         *                                 raumName
                         *                         );
                         *                         spielView.show();
                         *                         view.close();
                         */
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

                LobbyController lobbyController = new LobbyController(verbindung, aktuellerSpieler, lobbyService, session);
                javafx.stage.Stage lobbyStage = new javafx.stage.Stage();
                org.sushi.client.gui.LobbyView lobbyView = new org.sushi.client.gui.LobbyView(lobbyStage, aktuellerSpieler, lobbyController);
                lobbyController.loadRoomsFromServer();
                lobbyStage.show();
            }
        });
    }
}