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

/**
 * Controller fuer die Spielansicht (Client).
 * Verwaltet die Spiel-Logik auf Client-Seite.
 * Verbindet die UI mit dem Server ueber HTTP.
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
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

    /**
     * Startet das Polling fuer Spiel-Updates vom Server.
     * Fragt alle 1.5 Sekunden den aktuellen Spielstatus ab.
     */
    private void starteSpielPolling() {
        pollingThread = new Thread(() -> {
            while (running) {
                try {
                    String url = "/spiel/status?raumName=" + raumName + "&spielerName=" + aktuellerSpieler.benutzername();
                    String response = verbindung.get(url);
                    if (response != null && !response.isEmpty()) {
                        verarbeiteServerAntwort(response);
                    }
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    // Fehler ignorieren
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

    /**
     * Verarbeitet die Server-Antwort fuer Spiel-Updates.
     */
    private void verarbeiteServerAntwort(String response) {
        try {
            System.out.println("Spiel-Update Empfangen: " + response);
            SpielStatusDTO status = Json.fromJson(response, SpielStatusDTO.class);
            if (status == null) {
                System.out.println("Kein gueltiger Spielstatus empfangen");
                return;
            }

            System.out.println("Spiel-Update Status: " + status.status());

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

        } catch (Exception e) {
            System.err.println("Fehler beim Parsen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Konvertiert eine Liste von Kartennamen in Karte-Objekte.
     */
    private List<Karte> convertStringToKarten(List<String> kartenNamen) {
        List<Karte> karten = new ArrayList<>();
        for (String name : kartenNamen) {
            String typ = getKartenTyp(name);
            karten.add(new DummyKarte(name, typ));
        }
        return karten;
    }

    /**
     * Bestimmt den Kartentyp aus dem Namen.
     */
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

    /**
     * Bestimmt den Punktwert einer Karte.
     */
    private int getKartenWert(Karte karte) {
        String name = karte.getName().toLowerCase();
        if (name.contains("lachs")) return 2;
        if (name.contains("thunfisch")) return 3;
        if (name.contains("ei")) return 1;
        return 0;
    }

    /**
     * Wird aufgerufen, wenn der Spieler eine Karte auswaehlt.
     * Die Karte wird ohne Bestaetigungsdialog gesendet.
     */
    public void onCardSelected(int kartenIndex, String kartenName) {
        if (wartetAufServer) {
            view.addChatMessage("System", "Bitte warten, andere Spieler sind noch am Überlegen...", "");
            return;
        }

        System.out.println("Karte gewählt: " + kartenName + " (Index: " + kartenIndex + ")");
        
        gewaehlteKarte = kartenName;
        gewaehlterIndex = kartenIndex;
        
        view.markCardAsSelected(kartenIndex);
        sendCardChoice();
    }

    /**
     * Bestaetigt die Auswahl und sendet die Karte an den Server.
     */
    public void confirmCardChoice() {
        // Wird nicht mehr verwendet - direktes Senden
    }

    /**
     * Sendet die gewaehlte Karte an den Server.
     */
    private void sendCardChoice() {
        if (gewaehlteKarte == null) {
            System.out.println("Keine Karte zum Senden!");
            return;
        }

        System.out.println("Sende Kartenwahl an Server: " + gewaehlteKarte);

        wartetAufServer = true;
        view.disableCards(true);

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

    /**
     * Wird aufgerufen, wenn alle Spieler ihre Karte gewaehlt haben.
     */
    public void onAllCardsSelected(Map<String, String> alleKarten) {
        Platform.runLater(() -> {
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
        });
    }

    /**
     * Wird aufgerufen, wenn eine neue Runde beginnt.
     */
    public void onNewRound(List<Karte> neueHand, int runde) {
        Platform.runLater(() -> {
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
        });
    }

    /**
     * Wird aufgerufen, wenn das Spiel beendet ist.
     */
    public void onGameEnd(String gewinner) {
        Platform.runLater(() -> {
            view.addChatMessage("System", "Spiel beendet! Gewinner: " + gewinner, "");
            view.disableCards(true);
            view.showInfo("Spiel beendet! Gewinner: " + gewinner);
        });
    }

    /**
     * Aktualisiert die Punkteanzeige.
     */
    public void updatePunkte(int punkte) {
        Platform.runLater(() -> view.updatePunkte(punkte));
    }

    /**
     * Aktualisiert die Rundenanzeige.
     */
    public void updateRunde(int runde) {
        Platform.runLater(() -> view.updateRunde(runde));
    }

    /**
     * Aktualisiert den Timer.
     */
    public void updateTimer(int sekunden) {
        Platform.runLater(() -> view.updateTimer(sekunden));
    }

    /**
     * Sendet eine Chat-Nachricht.
     */
    public void onSendMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        view.addChatMessage(aktuellerSpieler.benutzername(), text, "Jetzt");
    }

    /**
     * Verlaesst das Spiel und schliesst die SpielView.
     */
    public void onLeaveGame() {
        System.out.println("Spiel wird verlassen: " + raumName);
        stopPolling();
        view.close();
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
     * Annuliert die Kartenauswahl.
     */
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
