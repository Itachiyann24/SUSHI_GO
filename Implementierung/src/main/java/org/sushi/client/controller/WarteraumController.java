package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.gui.WarteraumView;
import org.sushi.client.network.ClientVerbindung;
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
    private final boolean isHost;
    private Thread pollingThread;
    private volatile boolean running = true;

    public WarteraumController(ClientVerbindung verbindung, SpielerDTO spieler, String raumName, boolean isHost) {
        this.verbindung = verbindung;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.isHost = isHost;
    }

    public void setView(WarteraumView view) {
        this.view = view;
    }

    /**
     * Startet das Polling für Raum-Updates.
     * Aktualisiert alle 3 Sekunden die Spielerliste.
     */
    public void startPolling() {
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

                                    Platform.runLater(() -> {
                                        if (view != null) {
                                            view.setRoomInfo(raumName, finalCurrentPlayers, finalMaxPlayers);
                                            view.updateSpielerListe(finalSpielerNamen);
                                            if (isHost) {
                                                view.setStartButtonEnabled(finalCurrentPlayers >= 2);
                                            }
                                        }
                                    });
                                    break;
                                }
                            }
                        }
                    }

                    // Warten 3 Sekunden (statt 2) für weniger Last
                    Thread.sleep(3000);

                } catch (InterruptedException e) {
                    System.out.println("Polling wurde gestoppt");
                    break;
                } catch (Exception e) {
                    // Nur bei echten Fehlern loggen, nicht bei leeren Antworten
                    if (!e.getMessage().contains("200") && !e.getMessage().contains("empty")) {
                        System.err.println("Polling Fehler: " + e.getMessage());
                    }
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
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
     * Startet das Spiel (nur für Host).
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
                        // TODO: Spielansicht öffnen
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
                // TODO: Lobby wieder öffnen
            }
        });
    }
}