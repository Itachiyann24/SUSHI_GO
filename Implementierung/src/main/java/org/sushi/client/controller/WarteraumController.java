package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.event.ChatMessageReceivedEvent;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.SpielView;
import org.sushi.client.gui.WarteraumView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.messages.Message;
import org.sushi.util.Json;

import java.time.LocalDateTime;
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
    private Thread chatPollingThread;
    private volatile boolean running = true;
    private final ClientEventBus eventBus;
    private final ChatClientService chatClientService;
    private final ClientSession session;

    public WarteraumController(ClientVerbindung verbindung, SpielerDTO spieler, String raumName, boolean isHost) {
        this.verbindung = verbindung;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.isHost = isHost;
        this.eventBus = new ClientEventBus();
        this.chatClientService = new ChatClientService(verbindung, eventBus);
        this.session = new ClientSession(spieler.benutzername());

        eventBus.subscribe(ChatMessageReceivedEvent.class, event -> {
            Platform.runLater(() -> {
                if (view != null) {
                    view.addChatMessage(event.getSender(), event.getText(), event.getTimestamp());
                }
            });
        });
    }

    public void setView(WarteraumView view) {
        this.view = view;
    }

    /**
     * Startet das Polling für Raum-Updates und Chat.
     * Aktualisiert alle 3 Sekunden die Spielerliste.
     */
    public void startPolling() {
        startRoomPolling();
        startChatPolling();
    }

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

                    // Warten 3 Sekunden für weniger Last
                    Thread.sleep(3000);

                } catch (InterruptedException e) {
                    System.out.println("Room Polling wurde gestoppt");
                    break;
                } catch (Exception e) {
                    // Nur bei echten Fehlern loggen
                    if (!e.getMessage().contains("200") && !e.getMessage().contains("empty")) {
                        System.err.println("Room Polling Fehler: " + e.getMessage());
                    }
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

    private void startChatPolling() {
        chatPollingThread = new Thread(() -> {
            while (running) {
                try {
                    chatClientService.fetchLastMessage();
                    Thread.sleep(1000); // Toutes les secondes
                } catch (InterruptedException e) {
                    System.out.println("Chat Polling wurde gestoppt");
                    break;
                } catch (Exception e) {
                    System.err.println("Chat Polling Fehler: " + e.getMessage());
                }
            }
        });
        chatPollingThread.setDaemon(true);
        chatPollingThread.start();
    }

    public void sendChatMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        new Thread(() -> {
            try {
                chatClientService.sendMessage(new Message(aktuellerSpieler.benutzername(), text, LocalDateTime.now()));
            } catch (Exception e) {
                System.err.println("Fehler beim Senden der Nachricht: " + e.getMessage());
            }
        }).start();
    }

    public void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
        if (chatPollingThread != null) {
            chatPollingThread.interrupt();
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
     * Öffnet die Spielansicht für alle Spieler.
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
                LobbyController lobbyController = new LobbyController(verbindung, aktuellerSpieler);
                javafx.stage.Stage lobbyStage = new javafx.stage.Stage();
                org.sushi.client.gui.LobbyView lobbyView = new org.sushi.client.gui.LobbyView(lobbyStage, aktuellerSpieler, lobbyController);
                lobbyController.loadRoomsFromServer();
                lobbyStage.show();
            }
        });
    }
}