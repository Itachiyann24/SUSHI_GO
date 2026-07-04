package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.stage.Stage;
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

public class WarteraumController {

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

    public WarteraumController(ClientVerbindung verbindung, SpielerDTO spieler, String raumName,
                               boolean isHost, LobbyService lobbyService, ClientSession session) {
        this.verbindung = verbindung;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.isHost = isHost;
        this.lobbyService = lobbyService;
        this.session = session;
        this.spielViewOpened = false;
    }

    public void setView(WarteraumView view) {
        this.view = view;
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
        statusThread = new Thread(() -> {
            while (running) {
                try {
                    String url = "/spiel/status?raumName=" + raumName;
                    String response = verbindung.get(url);
                    System.out.println("GameStatus Polling Response: " + response);

                    if (response != null && !response.isEmpty()) {
                        try {
                            SpielStatusDTO status = Json.fromJson(response, SpielStatusDTO.class);
                            if (status != null) {
                                String stat = status.status();
                                System.out.println("Status reçu: " + stat);

                                // ⬇️ SI LE JEU EST EN COURS ET QUE LA VUE N'EST PAS ENCORE OUVERTE
                                if (!"NO_GAME".equals(stat) && stat != null && !spielViewOpened) {
                                    // Vérifier que c'est bien un statut de jeu
                                    if ("WAITING".equals(stat) || "REVEAL".equals(stat) ||
                                            "NEW_ROUND".equals(stat) || "GAME_END".equals(stat)) {

                                        System.out.println("Spiel erkannt! Öffne Spielansicht...");
                                        // ⬇️ IMPORTANT : Ouvrir la vue sur le FX Thread
                                        Platform.runLater(() -> {
                                            openSpielView();
                                        });
                                        // ⬇️ Arrêter le polling après avoir trouvé le jeu
                                        running = false;
                                        break;
                                    }
                                }
                            }
                        } catch (Exception e) {
                            // Si le parsing échoue, vérifier si la réponse contient un status
                            if (!spielViewOpened &&
                                    (response.contains("\"status\":\"WAITING\"") ||
                                            response.contains("\"status\":\"REVEAL\"") ||
                                            response.contains("\"status\":\"NEW_ROUND\"") ||
                                            response.contains("\"status\":\"GAME_END\""))) {
                                System.out.println("Spiel erkannt! Öffne Spielansicht...");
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

    /**
     * Ouvre la SpielView et ferme le Warteraum.
     * Vérifie que la vue n'est pas déjà ouverte.
     */
    private void openSpielView() {
        // ⬇️ Vérification plus stricte
        if (spielViewOpened) {
            System.out.println("⚠️ SpielView déjà ouverte, ignore...");
            return;
        }

        if (view == null) {
            System.err.println("⚠️ view est null, impossible d'ouvrir SpielView");
            return;
        }

        System.out.println("🎮 Öffne SpielView für: " + aktuellerSpieler.benutzername());
        spielViewOpened = true;

        // ⬇️ Récupérer le Stage du Warteraum
        Stage warteraumStage = view.getStage();
        if (warteraumStage != null) {
            System.out.println("Ferme le Warteraum...");
            warteraumStage.close();
        } else {
            System.err.println("⚠️ warteraumStage est null, impossible de fermer");
        }

        // ⬇️ Ouvrir la SpielView
        System.out.println("Ouvre la SpielView...");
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
        System.out.println("✅ SpielView ouverte !");
    }

    public void startGame() {
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) {
                    view.showError("Nur der Host kann das Spiel starten!");
                }
            });
            return;
        }

        System.out.println("🎮 Starte Spiel in Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = "{\"raumName\":\"" + raumName + "\", \"host\":\"" + aktuellerSpieler.benutzername() + "\"}";
                String response = verbindung.post("/rooms/start", jsonRequest);
                System.out.println("StartGame Antwort: " + response);

                Platform.runLater(() -> {
                    if (view != null) {
                        view.showInfo("Spiel wird gestartet!");
                        // ⬇️ NE PAS OUVRIR ICI - le polling le fera
                        // openSpielView();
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