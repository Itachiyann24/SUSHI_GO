package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.stage.Stage;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.event.GameStartedEvent;
import org.sushi.client.gui.SpielView;
import org.sushi.client.gui.WarteraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.server.service.LobbyService;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielerDTO;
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
    private final ClientEventBus eventBus;

    /**
     * Konstruktor für den WarteraumController.
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param spieler Der aktuelle Spieler
     * @param raumName Der Name des Raums
     * @param isHost Ob der Spieler der Host ist
     * @param lobbyService Der LobbyService
     * @param session Die Client-Session
     */
    public WarteraumController(ClientVerbindung verbindung, SpielerDTO spieler, String raumName,
                               boolean isHost, LobbyService lobbyService, ClientSession session, ClientEventBus eventBus) {
        this.verbindung = verbindung;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.isHost = isHost;
        this.lobbyService = lobbyService;
        this.session = session;
        this.eventBus = eventBus;

        subscribeToGameStart();
    }

    private void subscribeToGameStart() {
        eventBus.subscribe(GameStartedEvent.class, event -> {
            if (!aktuellerSpieler.benutzername().equals(event.getHost())) {
                Platform.runLater(() -> openGame(event.getRaumName()));
            }
        });
    }

    private void openGame(String raumName) {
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



    /**
     * Setzt die View-Referenz für diesen Controller.
     *
     * @param view Die WarteraumView-Instanz
     */
    public void setView(WarteraumView view) {
        this.view = view;
    }

    /**
     * Startet das Polling für Raum-Updates.
     * Aktualisiert alle 3 Sekunden die Spielerliste.
     */
    public void startPolling() {
        startRoomPolling();
    }

    /**
     * Startet das Polling für Raum-Updates.
     */
    private void startRoomPolling() {
        pollingThread = new Thread(() -> {
            while (running) {
                try {
                    // Raumliste vom Server abrufen
                    String response = verbindung.get("/rooms/list");

                    if (response != null && !response.isEmpty()) {
                        List<SpielRaumDTO> raeume = Json.fromJsonArray(response, SpielRaumDTO.class);

                        if (raeume != null) {
                            for (SpielRaumDTO raum : raeume) {
                                if (raum.name().equals(raumName)) {
                                    int currentPlayers = raum.spielerList() != null ? raum.spielerList().size() : 0;
                                    int maxPlayers = raum.maxSpieler();

                                    // Host-Status aktualisieren
                                    if (raum.host() != null) {
                                        isHost = raum.host().benutzername().equals(aktuellerSpieler.benutzername());
                                    }

                                    // Spielernamen für die Anzeige vorbereiten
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

                    // Prüfen ob das Spiel bereits gestartet wurde
                    pruefeSpielStatus();

                    // Warten 3 Sekunden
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

    /**
     * Prüft ob das Spiel gestartet wurde und öffnet die Spielansicht für alle Spieler.
     */
    private void pruefeSpielStatus() {
        try {
            String response = verbindung.get("/spiel/status?raum=" + raumName);
            System.out.println("Spielstatus Prüfung für " + raumName + ": " + response);

            if (response != null && !response.isEmpty()) {
                // Verschiedene Bedingungen prüfen, ob das Spiel aktiv ist
                boolean spielAktiv = false;

                // Keine Fehlermeldung
                if (!response.contains("Kein aktives Spiel") && !response.contains("\"success\":false")) {
                    spielAktiv = true;
                }

                // Erfolgreicher Status
                if (response.contains("\"status\":\"WAITING\"") ||
                        response.contains("\"status\":\"REVEAL\"") ||
                        response.contains("\"status\":\"NEW_ROUND\"") ||
                        response.contains("\"sessionAktiv\":true")) {
                    spielAktiv = true;
                }

                if (spielAktiv) {
                    System.out.println("Spiel wurde gestartet! Öffne Spielansicht für " + aktuellerSpieler.benutzername());

                    Platform.runLater(() -> {
                        if (view != null) {
                            view.showInfo("Das Spiel beginnt!");

                            // Spielansicht öffnen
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
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Fehler bei Spielstatus-Prüfung: " + e.getMessage());
        }
    }

    /**
     * Stoppt das Polling.
     */
    public void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
    }

    /**
     * Stoppt das Polling (Alias für Konsistenz).
     */
    public void onStop() {
        stopPolling();
    }

    /**
     * Startet das Spiel (nur für Host).
     * Sendet die Anfrage an den Server und öffnet die Spielansicht.
     */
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

                        eventBus.publish(new GameStartedEvent(raumName, session.getBenutzername()));

                        // Spielansicht öffnen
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

    /**
     * Verlässt den Raum und kehrt zur Lobby zurück.
     */
    public void leaveRoom() {
        System.out.println("Verlasse Raum: " + raumName);
        stopPolling();
        Platform.runLater(() -> {
            if (view != null) {
                view.close();

                // Lobby wieder öffnen
                LobbyController lobbyController = new LobbyController(verbindung, aktuellerSpieler, lobbyService, session, eventBus);
                javafx.stage.Stage lobbyStage = new javafx.stage.Stage();
                org.sushi.client.gui.LobbyView lobbyView = new org.sushi.client.gui.LobbyView(lobbyStage, aktuellerSpieler, lobbyController);
                lobbyController.loadRoomsFromServer();
                lobbyStage.show();
            }
        });
    }
}