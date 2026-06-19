package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.gui.SpielView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.dto.SpielStatusDTO;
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
        try {
            // JSON in SpielStatusDTO parsen
            SpielStatusDTO status = Json.fromJson(response, SpielStatusDTO.class);

            if (status == null) {
                System.out.println("Kein gültiger Spielstatus empfangen");
                return;
            }

            System.out.println("Spiel-Update: " + status.status());

            // Punkte aktualisieren (falls vorhanden)
            if (status.eigenePunkte() > 0) {
                updatePunkte(status.eigenePunkte());
            }

            // Runde aktualisieren (falls vorhanden)
            if (status.aktuelleRunde() > 0 && status.aktuelleRunde() != aktuelleRunde) {
                aktuelleRunde = status.aktuelleRunde();
                updateRunde(aktuelleRunde);
            }

            // Zug aktualisieren (falls vorhanden)
            if (status.aktuellerZug() > 0 && status.aktuellerZug() != aktuellerZug) {
                aktuellerZug = status.aktuellerZug();
            }

            // --- Status-basierte Aktionen ---

            // 1. Alle Spieler haben gewählt -> Karten aufdecken
            if ("REVEAL".equals(status.status()) && status.alleKarten() != null && !status.alleKarten().isEmpty()) {
                onAllCardsSelected(status.alleKarten());
            }

            // 2. Neue Runde beginnt -> neue Karten laden
            if ("NEW_ROUND".equals(status.status())) {
                // TODO: Neue Karten vom Server laden
                // Die Karten werden über den Endpoint /spiel/hand geladen
                // oder der Server schickt sie direkt im Status mit
                if (status.alleKarten() != null && !status.alleKarten().isEmpty()) {
                    // Wenn der Server die Karten mitgeschickt hat
                    // TODO: Karten aus status in Hand umwandeln
                }
            }

            // 3. Spiel beendet -> Gewinner anzeigen
            if ("GAME_END".equals(status.status()) && status.gewinner() != null) {
                onGameEnd(status.gewinner());
            }

            // 4. Warten auf andere Spieler (nichts tun, nur Status anzeigen)
            if ("WAITING".equals(status.status())) {
                // Optional: UI anzeigen dass gewartet wird
            }

        } catch (Exception e) {
            System.err.println("Fehler beim Parsen der Server-Antwort: " + e.getMessage());
            e.printStackTrace();
        }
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
                    view.addChatMessage("System", "Sie haben '" + gewaehlteKarte + "' gewählt. Warte auf andere Spieler...", "");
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
            // UI entsperren
            wartetAufServer = false;
            view.disableCards(false);
            gewaehlteKarte = null;
            gewaehlterIndex = -1;

            // Auslage leeren und neue Karten anzeigen
            view.clearAuslage();
            for (Map.Entry<String, String> entry : alleKarten.entrySet()) {
                String spielerName = entry.getKey();
                String kartenName = entry.getValue();
                String typ = getKartenTyp(kartenName);
                view.addCardToAuslage(spielerName, kartenName, typ);
            }

            // Weiter zum nächsten Zug
            aktuellerZug++;
            view.updateTimer(30);
            view.addChatMessage("System", "Runde " + aktuelleRunde + ", Zug " + aktuellerZug + " beginnt!", "");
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
                int wert = getKartenWert(karte);

                view.addCardToHand(karte.getName(), typ, wert, () -> onCardSelected(index, karte.getName()));
            }

            view.addChatMessage("System", "Runde " + runde + " beginnt! Wählen Sie eine Karte.", "");
        });
    }

    /**
     * Wird aufgerufen, wenn das Spiel beendet ist
     *
     * @param gewinner Name des Gewinners
     */
    public void onGameEnd(String gewinner) {
        Platform.runLater(() -> {
            view.addChatMessage("System", "🏆 Das Spiel ist beendet! Gewinner: " + gewinner + " 🏆", "");
            view.disableCards(true);
            view.showInfo("Spiel beendet! Gewinner: " + gewinner);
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
     * Aktualisiert die Rundenanzeige
     *
     * @param runde Die neue Rundennummer
     */
    public void updateRunde(int runde) {
        Platform.runLater(() -> view.updateRunde(runde));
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
     * Gibt den Kartentyp als String zurück
     */
    private String getKartenTyp(String kartenName) {
        String name = kartenName.toLowerCase();
        if (name.contains("maki")) return "maki";
        if (name.contains("tempura")) return "tempura";
        if (name.contains("sashimi")) return "sashimi";
        if (name.contains("nigiri")) return "nigiri";
        if (name.contains("wasabi")) return "wasabi";
        if (name.contains("pudding")) return "pudding";
        if (name.contains("staebchen")) return "staebchen";
        if (name.contains("teigtasche")) return "teigtasche";
        return "karte";
    }

    /**
     * Gibt den Punktwert der Karte zurück
     */
    private int getKartenWert(Karte karte) {
        String name = karte.getName().toLowerCase();
        if (name.contains("lachs")) return 2;
        if (name.contains("thunfisch")) return 3;
        if (name.contains("ei")) return 1;
        return 0;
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
        System.out.println("Nachricht gesendet: " + text);
        view.addChatMessage(aktuellerSpieler.benutzername(), text, "Jetzt");
    }

    public void onLeaveGame() {
        System.out.println("Spiel wird verlassen: " + raumName);
        stopPolling();
        view.close();
    }
}