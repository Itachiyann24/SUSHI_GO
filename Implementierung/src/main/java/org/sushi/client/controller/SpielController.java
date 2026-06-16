package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.gui.SpielView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.model.Karte;
import org.sushi.util.Json;

import java.util.List;
import java.util.Map;

/**
 * Controller für die Spielansicht.
 * Verwaltet die Spiel-Logik auf Client-Seite.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class SpielController {

    private ClientVerbindung verbindung;
    private ClientSession session;
    private SpielerDTO aktuellerSpieler;
    private String raumName;
    private SpielView view;

    // Spielzustand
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

        // Starte Polling für Spiel-Updates
        starteSpielPolling();
    }

    public void setView(SpielView view) {
        this.view = view;
    }

    /**
     * Startet das Polling für Spiel-Updates vom Server
     */
    private void starteSpielPolling() {
        pollingThread = new Thread(() -> {
            while (running) {
                try {
                    // TODO: Endpoint für Spiel-Updates
                    String response = verbindung.get("/spiel/status?raum=" + raumName);
                    if (response != null && !response.isEmpty()) {
                        verarbeiteServerAntwort(response);
                    }
                    Thread.sleep(1500); // Alle 1.5 Sekunden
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
     * Verarbeitet die Server-Antwort für Spiel-Updates
     */
    private void verarbeiteServerAntwort(String response) {
        // TODO: JSON parsen und entsprechende Aktionen ausführen
        System.out.println("Spiel-Update: " + response);
    }

    /**
     * Wird aufgerufen, wenn der Spieler eine Karte auswählt
     *
     * @param kartenIndex Der Index der gewählten Karte
     * @param kartenName Der Name der Karte
     */
    public void onCardSelected(int kartenIndex, String kartenName) {
        if (wartetAufServer) {
            view.addChatMessage("System", "Bitte warten, andere Spieler sind noch am Überlegen...", "");
            return;
        }

        System.out.println("Karte gewählt: " + kartenName + " (Index: " + kartenIndex + ")");
        gewaehlteKarte = kartenName;
        gewaehlterIndex = kartenIndex;

        // Visuelles Feedback: Karte hervorheben
        view.markCardAsSelected(kartenIndex);

        // Bestätigungsdialog anzeigen
        view.showConfirmationDialog(kartenName, this::confirmCardChoice);
    }

    /**
     * Bestätigt die Auswahl der Karte
     */
    public void confirmCardChoice() {
        if (gewaehlteKarte == null) {
            view.showError("Bitte wählen Sie zuerst eine Karte aus!");
            return;
        }

        // Sende die gewählte Karte an den Server
        sendCardChoice();
    }

    /**
     * Sendet die gewählte Karte an den Server
     */
    private void sendCardChoice() {
        if (gewaehlteKarte == null) return;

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

        new Thread(() -> {
            try {
                String response = verbindung.post("/spiel/waehleKarte", jsonRequest);
                System.out.println("Kartenwahl Antwort: " + response);

                Platform.runLater(() -> {
                    // Karte aus der Hand entfernen
                    view.removeCardFromHand(gewaehlterIndex);

                    // Warten auf andere Spieler
                    view.addChatMessage("System", "Sie haben " + gewaehlteKarte + " gewählt. Warte auf andere Spieler...", "");
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    view.showError("Fehler beim Senden der Karte: " + e.getMessage());
                    wartetAufServer = false;
                    view.disableCards(false);
                });
            }
        }).start();
    }

    /**
     * Wird aufgerufen, wenn alle Spieler ihre Karte gewählt haben
     *
     * @param alleKarten Map von Spielername zu Kartenname
     */
    public void onAllCardsSelected(Map<String, String> alleKarten) {
        Platform.runLater(() -> {
            wartetAufServer = false;
            view.disableCards(false);
            gewaehlteKarte = null;
            gewaehlterIndex = -1;

            // Karten in der Auslage anzeigen
            for (Map.Entry<String, String> entry : alleKarten.entrySet()) {
                view.addCardToAuslage(entry.getKey(), entry.getValue(), "karte");
            }

            // Weiter zum nächsten Zug
            aktuellerZug++;
            view.updateTimer(30); // Timer zurücksetzen
            view.addChatMessage("System", "Runde " + aktuelleRunde + ", Zug " + aktuellerZug, "");
        });
    }

    /**
     * Wird aufgerufen, wenn eine neue Runde beginnt
     *
     * @param neueHand Die neue Hand des Spielers
     * @param runde Die neue Rundennummer
     */
    public void onNewRound(List<Karte> neueHand, int runde) {
        Platform.runLater(() -> {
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

            // Neue Karten anzeigen
            for (int i = 0; i < neueHand.size(); i++) {
                Karte karte = neueHand.get(i);
                final int index = i;
                String typ = karte.getTyp() != null ? karte.getTyp().toString() : "karte";
                int wert = 0; // TODO: Punktwert der Karte ermitteln

                view.addCardToHand(karte.getName(), typ, wert, () -> onCardSelected(index, karte.getName()));
            }

            view.addChatMessage("System", "Runde " + runde + " beginnt! Wählen Sie eine Karte.", "");
        });
    }

    /**
     * Aktualisiert die Punkteanzeige
     *
     * @param punkte Die neuen Punkte
     */
    public void updatePunkte(int punkte) {
        Platform.runLater(() -> view.updatePunkte(punkte));
    }

    /**
     * Aktualisiert den Timer
     *
     * @param sekunden Verbleibende Sekunden
     */
    public void updateTimer(int sekunden) {
        Platform.runLater(() -> view.updateTimer(sekunden));
    }

    /**
     * Beendet das Polling
     */
    public void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
    }

    public void onSendMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        // TODO: Nachricht an Server senden
        System.out.println("Nachricht gesendet: " + text);
        view.addChatMessage(aktuellerSpieler.benutzername(), text, "Jetzt");
    }

    public void onLeaveGame() {
        System.out.println("Spiel wird verlassen: " + raumName);
        stopPolling();
        // TODO: Zurück zur Lobby
        view.close();
    }
}