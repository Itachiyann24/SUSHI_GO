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
 * Controller für die Spielansicht (Client).
 * Verwaltet die Spiel-Logik auf Client-Seite.
 * Verbindet die UI mit dem Server über HTTP.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class SpielController {

    // ========== CLIENT-VERBINDUNGEN ==========

    /** Die HTTP-Verbindung zum Server für API-Aufrufe */
    private ClientVerbindung verbindung;

    /** Die Client-Session für den aktuellen Spieler */
    private ClientSession session;

    /** Der aktuell eingeloggte Spieler (DTO) */
    private SpielerDTO aktuellerSpieler;

    /** Der Name des Spielraums */
    private String raumName;

    /** Die zugehörige View-Instanz für UI-Updates */
    private SpielView view;

    // ========== SPIELZUSTAND ==========

    /** Die aktuelle Hand des Spielers */
    private List<Karte> aktuelleHand;

    /** Die aktuelle Runde (1-3) */
    private int aktuelleRunde = 1;

    /** Der aktuelle Zug innerhalb der Runde */
    private int aktuellerZug = 1;

    /** Flag ob der Spieler auf den Server wartet */
    private boolean wartetAufServer = false;

    /** Die gewählte Karte (Name) */
    private String gewaehlteKarte = null;

    /** Der Index der gewählten Karte in der Hand */
    private int gewaehlterIndex = -1;

    /** Der Thread für das Polling */
    private Thread pollingThread;

    /** Flag ob das Polling läuft */
    private volatile boolean running = true;

    // ========== ÖFFENTLICHE METHODEN ==========

    /**
     * Initialisiert den Controller.
     * Wird von der SpielView beim Erstellen aufgerufen.
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param session Die Client-Session
     * @param spieler Der aktuelle Spieler
     * @param raumName Der Name des Spielraums
     */
    public void init(ClientVerbindung verbindung, ClientSession session,
                     SpielerDTO spieler, String raumName) {
        this.verbindung = verbindung;
        this.session = session;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        starteSpielPolling();
    }

    /**
     * Setzt die View-Referenz für diesen Controller.
     * Wird von der SpielView nach ihrer Initialisierung aufgerufen.
     *
     * @param view Die SpielView-Instanz
     */
    public void setView(SpielView view) {
        this.view = view;
    }

    // ========== POLLING ==========

    /**
     * Startet das Polling für Spiel-Updates vom Server.
     * Fragt alle 1.5 Sekunden den aktuellen Spielstatus ab.
     * Läuft in einem separaten Thread.
     */
    private void starteSpielPolling() {
        pollingThread = new Thread(() -> {
            while (running) {
                try {
                    String response = verbindung.get("/spiel/status?raum=" + raumName);
                    if (response != null && !response.isEmpty()) {
                        verarbeiteServerAntwort(response);
                    }
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    // Fehler ignorieren, da Polling kontinuierlich läuft
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
    }

    /**
     * Verarbeitet die Server-Antwort für Spiel-Updates.
     * Parst die JSON-Antwort und führt die entsprechenden Aktionen aus.
     *
     * @param response Die JSON-Antwort vom Server
     */
    private void verarbeiteServerAntwort(String response) {
        try {
            SpielStatusDTO status = Json.fromJson(response, SpielStatusDTO.class);
            if (status == null) {
                System.out.println("Kein gültiger Spielstatus empfangen");
                return;
            }

            System.out.println("Spiel-Update: " + status.status());

            // Punkte aktualisieren
            if (status.eigenePunkte() > 0) {
                updatePunkte(status.eigenePunkte());
            }

            // Runde aktualisieren
            if (status.aktuelleRunde() > 0 && status.aktuelleRunde() != aktuelleRunde) {
                aktuelleRunde = status.aktuelleRunde();
                updateRunde(aktuelleRunde);
            }

            // Zug aktualisieren
            if (status.aktuellerZug() > 0 && status.aktuellerZug() != aktuellerZug) {
                aktuellerZug = status.aktuellerZug();
            }

            // --- Status-basierte Aktionen ---

            // 1. Alle Spieler haben gewählt -> Karten aufdecken
            if ("REVEAL".equals(status.status()) && status.alleKarten() != null) {
                onAllCardsSelected(status.alleKarten());
            }

            // 2. Neue Runde -> neue Karten laden
            if ("NEW_ROUND".equals(status.status()) && status.handKarten() != null) {
                List<Karte> neueHand = convertStringToKarten(status.handKarten());
                onNewRound(neueHand, status.aktuelleRunde());
            }

            // 3. Spiel beendet -> Gewinner anzeigen
            if ("GAME_END".equals(status.status()) && status.gewinner() != null) {
                onGameEnd(status.gewinner());
            }

        } catch (Exception e) {
            System.err.println("Fehler beim Parsen der Server-Antwort: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== KARTEN-KONVERTIERUNG ==========

    /**
     * Konvertiert eine Liste von Kartennamen in Karte-Objekte.
     * Verwendet DummyKarte für temporäre Darstellung.
     *
     * @param kartenNamen Liste der Kartennamen
     * @return Liste der Karte-Objekte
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
     *
     * @param kartenName Der Name der Karte
     * @return Der Kartentyp als String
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
     *
     * @param karte Die Karte
     * @return Der Punktwert
     */
    private int getKartenWert(Karte karte) {
        String name = karte.getName().toLowerCase();
        if (name.contains("lachs")) return 2;
        if (name.contains("thunfisch")) return 3;
        if (name.contains("ei")) return 1;
        return 0;
    }

    // ========== KARTENAUSWAHL ==========

    /**
     * Wird aufgerufen, wenn der Spieler eine Karte auswählt (UI-Event).
     * Speichert die gewählte Karte und zeigt Bestätigungsdialog.
     *
     * @param kartenIndex Der Index der gewählten Karte
     * @param kartenName Der Name der Karte
     */
    public void onCardSelected(int kartenIndex, String kartenName) {
        // Prüfen ob der Spieler auf den Server wartet
        if (wartetAufServer) {
            view.addChatMessage("System", "Bitte warten, andere Spieler sind noch am Überlegen...", "");
            return;
        }

        System.out.println("Karte gewählt: " + kartenName + " (Index: " + kartenIndex + ")");
        gewaehlteKarte = kartenName;
        gewaehlterIndex = kartenIndex;

        // Visuelles Feedback
        view.markCardAsSelected(kartenIndex);

        // Bestätigungsdialog anzeigen
        view.showConfirmationDialog(kartenName, this::confirmCardChoice);
    }

    /**
     * Bestätigt die Auswahl der Karte und sendet sie an den Server.
     * Wird vom Bestätigungsdialog aufgerufen.
     */
    public void confirmCardChoice() {
        if (gewaehlteKarte == null) {
            view.showError("Bitte wählen Sie zuerst eine Karte aus!");
            return;
        }
        sendCardChoice();
    }

    /**
     * Sendet die gewählte Karte an den Server.
     * Erstellt ein KartenWahlDTO und sendet es per HTTP-POST.
     */
    private void sendCardChoice() {
        if (gewaehlteKarte == null) return;

        // UI sperren
        wartetAufServer = true;
        view.disableCards(true);

        // DTO erstellen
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
                    // UI entsperren
                    wartetAufServer = false;
                    view.disableCards(false);
                });
            }
        }).start();
    }

    // ========== SPIEL-EREIGNISSE ==========

    /**
     * Wird aufgerufen, wenn alle Spieler ihre Karte gewählt haben.
     * Zeigt alle gewählten Karten in der Auslage an.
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
     * Wird aufgerufen, wenn eine neue Runde beginnt.
     * Zeigt die neue Hand des Spielers an.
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

            // UI zurücksetzen
            view.clearHand();
            view.clearAuslage();
            view.updateRunde(runde);
            view.updateTimer(30);

            // Neue Karten anzeigen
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
     * Zeigt den Gewinner an.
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

    // ========== UI-UPDATES ==========

    /**
     * Aktualisiert die Punkteanzeige.
     *
     * @param punkte Die neuen Punkte
     */
    public void updatePunkte(int punkte) {
        Platform.runLater(() -> view.updatePunkte(punkte));
    }

    /**
     * Aktualisiert die Rundenanzeige.
     *
     * @param runde Die neue Rundennummer
     */
    public void updateRunde(int runde) {
        Platform.runLater(() -> view.updateRunde(runde));
    }

    /**
     * Aktualisiert den Timer.
     *
     * @param sekunden Verbleibende Sekunden
     */
    public void updateTimer(int sekunden) {
        Platform.runLater(() -> view.updateTimer(sekunden));
    }

    // ========== CHAT & VERLASSEN ==========

    /**
     * Sendet eine Chat-Nachricht.
     *
     * @param text Der Nachrichtentext
     */
    public void onSendMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        System.out.println("Nachricht gesendet: " + text);
        view.addChatMessage(aktuellerSpieler.benutzername(), text, "Jetzt");
    }

    /**
     * Verlässt das Spiel und schließt die SpielView.
     */
    public void onLeaveGame() {
        System.out.println("Spiel wird verlassen: " + raumName);
        stopPolling();
        view.close();
    }

    // ========== POLLING-STEUERUNG ==========

    /**
     * Stoppt das Polling.
     * Wird beim Verlassen des Spiels aufgerufen.
     */
    public void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
    }
}