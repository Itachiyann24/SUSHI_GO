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
 * @version 2.0
 */
public class WarteraumController {

    /** Die HTTP-Verbindung zum Server */
    private final ClientVerbindung verbindung;

    /** Der aktuell eingeloggte Spieler */
    private final SpielerDTO aktuellerSpieler;

    /** Der Name des Spielraums */
    private final String raumName;

    /** Die zugehoerige View-Instanz */
    private WarteraumView view;

    /** Flag, ob der aktuelle Spieler der Host ist */
    private boolean isHost;

    /** Thread fuer das Polling */
    private Thread pollingThread;

    /** Flag, ob das Polling laeuft */
    private volatile boolean running = true;

    /** Die Client-Session */
    private final ClientSession session;

    /** Der LobbyService fuer die Raumverwaltung */
    private final LobbyService lobbyService;

    /**
     * Konstruktor fuer den WarteraumController.
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param spieler Der aktuelle Spieler
     * @param raumName Der Name des Raums
     * @param isHost Ob der Spieler der Host ist
     * @param lobbyService Der LobbyService
     * @param session Die Client-Session
     */
    public WarteraumController(ClientVerbindung verbindung, SpielerDTO spieler, String raumName,
                               boolean isHost, LobbyService lobbyService, ClientSession session) {
        this.verbindung = verbindung;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.isHost = isHost;
        this.lobbyService = lobbyService;
        this.session = session;
    }

    /**
     * Setzt die View-Referenz fuer diesen Controller.
     *
     * @param view Die WarteraumView-Instanz
     */
    public void setView(WarteraumView view) {
        this.view = view;
    }

    // ============================================================
    // BOT-METHODEN
    // ============================================================

    /**
     * Fuegt einen Bot zum Raum hinzu.
     * Wird nur vom Host aufgerufen.
     *
     * @param botType Der Typ des Bots ("Einfach" oder "Komplex")
     */
    public void addBot(String botType) {
        // Prüfen ob der Spieler der Host ist
        if (!isHost) {
            Platform.runLater(() -> {
                if (view != null) {
                    view.showError("Nur der Host kann Bots hinzufuegen!");
                }
            });
            return;
        }

        System.out.println("Fuege Bot hinzu (Typ: " + botType + ") im Raum: " + raumName);

        new Thread(() -> {
            try {
                // JSON-Anfrage erstellen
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
                        view.showInfo("🤖 Bot (" + botType + ") wurde hinzugefuegt!");
                        // Raumliste wird automatisch durch Polling aktualisiert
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

    // ============================================================
    // POLLING
    // ============================================================

    /**
     * Startet das Polling fuer Raum-Updates.
     * Aktualisiert alle 3 Sekunden die Spielerliste.
     */
    public void startPolling() {
        startRoomPolling();
        startGameStatusPolling();
    }

    /**
     * Startet das Polling fuer Raum-Updates.
     * Holt die Raumliste vom Server und aktualisiert die Anzeige.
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
     * Aktualisiert die UI mit den Raum-Daten.
     *
     * @param raum Der aktuelle Raum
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

                // Bot-Button-Status aktualisieren (nur Host, max. 5 Spieler)
                if (view.getAddBotButton() != null) {
                    view.getAddBotButton().setDisable(!finalIsHost || finalCurrentPlayers >= finalMaxPlayers);
                }
            }
        });
    }

    /**
     * Startet das Polling fuer den Spielstatus.
     * Prueft alle 2 Sekunden, ob das Spiel gestartet wurde.
     */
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

    // ============================================================
    // SPIEL-START & VERLASSEN
    // ============================================================

    /**
     * Oeffnet die Spielansicht.
     * Wird aufgerufen, wenn das Spiel gestartet wurde.
     */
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

    /**
     * Startet das Spiel (nur fuer Host).
     * Sendet die Anfrage an den Server und oeffnet die Spielansicht.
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

        System.out.println("Starte Spiel in Raum: " + raumName);

        new Thread(() -> {
            try {
                String jsonRequest = "{\"raumName\":\"" + raumName + "\", \"host\":\"" + aktuellerSpieler.benutzername() + "\"}";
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

    /**
     * Verlaesst den Raum und kehrt zur Lobby zurueck.
     */
    public void leaveRoom() {
        System.out.println("Verlasse Raum: " + raumName);
        stopPolling();
        Platform.runLater(() -> {
            if (view != null) {
                view.close();

                LobbyController lobbyController = new LobbyController(verbindung, aktuellerSpieler, lobbyService, session);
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
     * Stoppt das Polling (Alias fuer Konsistenz).
     */
    public void onStop() {
        stopPolling();
    }

    // ============================================================
    // GETTER
    // ============================================================

    public boolean isHost() {
        return isHost;
    }

    public String getRaumName() {
        return raumName;
    }

    public ClientSession getSession() {
        return session;
    }

    public ClientVerbindung getVerbindung() {
        return verbindung;
    }
}
