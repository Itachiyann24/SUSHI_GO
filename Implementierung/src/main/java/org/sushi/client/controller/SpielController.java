package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.gui.SpielView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.model.DummyKarte;
import org.sushi.shared.model.Karte;
import org.sushi.util.Json;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SpielController {

    private ClientVerbindung verbindung;
    private ClientSession session;
    private SpielerDTO aktuellerSpieler;
    private String raumName;
    private SpielView view;

    private List<Karte> aktuelleHand;
    private int aktuelleRunde = 1;
    private int aktuellerZug = 1;
    private boolean wartetAufServer = false;
    private String gewaehlteKarte = null;
    private int gewaehlterIndex = -1;
    private Thread pollingThread;
    private volatile boolean running = true;

    public void init(ClientVerbindung verbindung, ClientSession session,
                     SpielerDTO spieler, String raumName) {
        this.verbindung = verbindung;
        this.session = session;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        starteSpielPolling();
    }

    public void setView(SpielView view) {
        this.view = view;
    }

    private void starteSpielPolling() {
        pollingThread = new Thread(() -> {
            while (running) {
                try {
                    String url = "/spiel/status?raumName=" + raumName + "&spielerName=" + aktuellerSpieler.benutzername();
                    String response = verbindung.get(url);
                    if (response != null && !response.isEmpty()) {
                        verarbeiteServerAntwort(response);
                    }
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    System.err.println("Polling Fehler: " + e.getMessage());
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

    private void verarbeiteServerAntwort(String response) {
        try {
            System.out.println("Spiel-Update Empfangen: " + response);
            SpielStatusDTO status = Json.fromJson(response, SpielStatusDTO.class);
            if (status == null) {
                System.out.println("Kein gültiger Spielstatus empfangen");
                return;
            }

            System.out.println("Spiel-Update Status: " + status.status());

            // Gegner aktualisieren - TOUJOURS sur le thread FX !
            updateGegner(status);

            // Mettre à jour l'UI sur le thread FX
            Platform.runLater(() -> {
                if (status.eigenePunkte() > 0) {
                    updatePunkte(status.eigenePunkte());
                }

                if (status.aktuelleRunde() > 0 && status.aktuelleRunde() != aktuelleRunde) {
                    aktuelleRunde = status.aktuelleRunde();
                    updateRunde(aktuelleRunde);
                }

                if (status.aktuellerZug() > 0 && status.aktuellerZug() != aktuellerZug) {
                    aktuellerZug = status.aktuellerZug();
                }

                if ("REVEAL".equals(status.status()) && status.alleKarten() != null) {
                    onAllCardsSelected(status.alleKarten());
                }

                if ("NEW_ROUND".equals(status.status()) && status.handKarten() != null) {
                    List<Karte> neueHand = convertStringToKarten(status.handKarten());
                    onNewRound(neueHand, status.aktuelleRunde());
                }

                if ("GAME_END".equals(status.status()) && status.gewinner() != null) {
                    onGameEnd(status.gewinner());
                }
            });

        } catch (Exception e) {
            System.err.println("Fehler beim Parsen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Aktualisiert die Anzeige der Gegner.
     * TOUJOURS sur le thread FX !
     */
    private void updateGegner(SpielStatusDTO status) {
        if (view == null) return;

        Platform.runLater(() -> {
            List<SpielerDTO> gegner = new ArrayList<>();

            // Adversaires simulés
            String currentPlayer = aktuellerSpieler != null ? aktuellerSpieler.benutzername() : "";

            if (!"Bot_3".equals(currentPlayer)) {
                gegner.add(new SpielerDTO("Bot_3", null));
            }
            if (!"michel".equals(currentPlayer)) {
                gegner.add(new SpielerDTO("michel", null));
            }
            if (!"jenner".equals(currentPlayer)) {
                gegner.add(new SpielerDTO("jenner", null));
            }

            int kartenProSpieler = 9;
            view.setGegner(gegner, kartenProSpieler);
        });
    }

    private List<Karte> convertStringToKarten(List<String> kartenNamen) {
        List<Karte> karten = new ArrayList<>();
        for (String name : kartenNamen) {
            String typ = getKartenTyp(name);
            karten.add(new DummyKarte(name, typ));
        }
        return karten;
    }

    private String getKartenTyp(String kartenName) {
        String name = kartenName.toLowerCase();
        if (name.contains("maki")) return "maki";
        if (name.contains("tempura")) return "tempura";
        if (name.contains("sashimi")) return "sashimi";
        if (name.contains("nigiri")) return "nigiri";
        if (name.contains("wasabi")) return "wasabi";
        if (name.contains("pudding")) return "pudding";
        if (name.contains("staebchen") || name.contains("stäbchen")) return "staebchen";
        if (name.contains("teigtasche") || name.contains("dumpling")) return "teigtasche";
        return "karte";
    }

    private int getKartenWert(Karte karte) {
        String name = karte.getName().toLowerCase();
        if (name.contains("lachs")) return 2;
        if (name.contains("thunfisch")) return 3;
        if (name.contains("ei")) return 1;
        return 0;
    }

    public void onCardSelected(int kartenIndex, String kartenName) {
        if (wartetAufServer) {
            view.addChatMessage("System", "Bitte warten, andere Spieler sind noch am Überlegen...", "");
            return;
        }

        System.out.println("Karte gewählt: " + kartenName + " (Index: " + kartenIndex + ")");
        gewaehlteKarte = kartenName;
        gewaehlterIndex = kartenIndex;

        Platform.runLater(() -> view.markCardAsSelected(kartenIndex));
        sendCardChoice();
    }

    private void sendCardChoice() {
        if (gewaehlteKarte == null) {
            System.out.println("Keine Karte zum Senden!");
            return;
        }

        System.out.println("Sende Kartenwahl an Server: " + gewaehlteKarte);

        wartetAufServer = true;
        Platform.runLater(() -> view.disableCards(true));

        KartenWahlDTO dto = new KartenWahlDTO(
                raumName,
                aktuellerSpieler.benutzername(),
                gewaehlterIndex,
                gewaehlteKarte,
                aktuelleRunde,
                aktuellerZug
        );

        String jsonRequest = Json.toJson(dto);
        System.out.println("JSON Request: " + jsonRequest);

        new Thread(() -> {
            try {
                String response = verbindung.post("/spiel/waehleKarte", jsonRequest);
                System.out.println("Kartenwahl Antwort: " + response);

                Platform.runLater(() -> {
                    view.removeCardFromHand(gewaehlterIndex);
                    view.addChatMessage("System", "Sie haben '" + gewaehlteKarte + "' gewählt.", "");
                    wartetAufServer = false;
                    view.disableCards(false);
                    gewaehlteKarte = null;
                    gewaehlterIndex = -1;
                });

            } catch (Exception e) {
                System.err.println("Fehler beim Senden der Karte: " + e.getMessage());
                e.printStackTrace();
                Platform.runLater(() -> {
                    view.showError("Fehler beim Senden der Karte: " + e.getMessage());
                    wartetAufServer = false;
                    view.disableCards(false);
                });
            }
        }).start();
    }

    public void onAllCardsSelected(Map<String, String> alleKarten) {
        System.out.println("REVEAL: Alle Karten wurden gewählt!");
        wartetAufServer = false;
        view.disableCards(false);
        gewaehlteKarte = null;
        gewaehlterIndex = -1;

        view.clearAuslage();
        for (Map.Entry<String, String> entry : alleKarten.entrySet()) {
            String spielerName = entry.getKey();
            String kartenName = entry.getValue();
            String typ = getKartenTyp(kartenName);
            view.addCardToAuslage(spielerName, kartenName, typ);
        }

        aktuellerZug++;
        view.updateTimer(30);
        view.addChatMessage("System", "Runde " + aktuelleRunde + ", Zug " + aktuellerZug + " beginnt!", "");
    }

    public void onNewRound(List<Karte> neueHand, int runde) {
        System.out.println("Neue Runde: " + runde);
        this.aktuelleHand = neueHand;
        this.aktuelleRunde = runde;
        this.aktuellerZug = 1;
        this.wartetAufServer = false;
        this.gewaehlteKarte = null;
        this.gewaehlterIndex = -1;

        view.clearHand();
        view.clearAuslage();
        view.updateRunde(runde);
        view.updateTimer(30);

        for (int i = 0; i < neueHand.size(); i++) {
            Karte karte = neueHand.get(i);
            final int index = i;
            String name = karte.getName();
            String typ = getKartenTyp(name);
            int wert = getKartenWert(karte);

            view.addCardToHand(name, typ, wert, () -> onCardSelected(index, name));
        }

        view.addChatMessage("System", "Runde " + runde + " beginnt! Wählen Sie eine Karte.", "");
    }

    public void onGameEnd(String gewinner) {
        view.addChatMessage("System", "Spiel beendet! Gewinner: " + gewinner, "");
        view.disableCards(true);
        view.showInfo("Spiel beendet! Gewinner: " + gewinner);
    }

    public void updatePunkte(int punkte) {
        view.updatePunkte(punkte);
    }

    public void updateRunde(int runde) {
        view.updateRunde(runde);
    }

    public void updateTimer(int sekunden) {
        view.updateTimer(sekunden);
    }

    public void onSendMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        view.addChatMessage(aktuellerSpieler.benutzername(), text, "Jetzt");
    }

    public void onLeaveGame() {
        System.out.println("Spiel wird verlassen: " + raumName);
        stopPolling();
        view.close();
    }

    public void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
    }

    public void cancelCardSelection() {
        gewaehlteKarte = null;
        gewaehlterIndex = -1;
        Platform.runLater(() -> {
            if (view != null) {
                view.disableCards(false);
                view.clearCardSelection();
            }
        });
    }
}