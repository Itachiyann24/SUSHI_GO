package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.gui.SpielView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.model.DummyKarte;
import org.sushi.shared.model.Karte;
import org.sushi.util.Json;

import java.util.ArrayList;
import java.util.HashMap;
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

    // ============================================================
    // FELDER
    // ============================================================

    /** HTTP-Verbindung zum Server */
    private ClientVerbindung verbindung;

    /** Client-Session fuer den aktuellen Spieler */
    private ClientSession session;

    /** Der aktuell eingeloggte Spieler (DTO) */
    private SpielerDTO aktuellerSpieler;

    /** Der Name des Spielraums */
    private String raumName;

    /** Die zugehoerige View-Instanz fuer UI-Updates */
    private SpielView view;

    /** Die aktuelle Hand des Spielers */
    private List<Karte> aktuelleHand;

    /** Die aktuelle Runde (1-3) */
    private int aktuelleRunde = 1;

    /** Der aktuelle Zug innerhalb der Runde */
    private int aktuellerZug = 1;

    /** Flag ob der Spieler auf den Server wartet */
    private boolean wartetAufServer = false;

    /** Die gewaehlte Karte (Name) */
    private String gewaehlteKarte = null;

    /** Der Index der gewaehlten Karte in der Hand */
    private int gewaehlterIndex = -1;

    /** Der Thread fuer das Polling */
    private Thread pollingThread;

    /** Flag ob das Polling laeuft */
    private volatile boolean running = true;

    // ============================================================
    // OEFFENTLICHE METHODEN
    // ============================================================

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
     * Setzt die View-Referenz fuer diesen Controller.
     *
     * @param view Die SpielView-Instanz
     */
    public void setView(SpielView view) {
        this.view = view;
    }

    // ============================================================
    // POLLING
    // ============================================================

    /**
     * Startet das Polling fuer Spiel-Updates vom Server.
     * Fragt alle 800ms den aktuellen Spielstatus ab.
     * Laeuft in einem separaten Thread.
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

    /**
     * Verarbeitet die Server-Antwort fuer Spiel-Updates.
     * Parst die JSON-Antwort und fuehrt die entsprechenden Aktionen aus.
     *
     * @param response Die JSON-Antwort vom Server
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

            // Gegner mit Avataren aktualisieren
            updateGegner();

            // UI-Updates auf dem FX-Thread ausfuehren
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

    // ============================================================
    // GEGNER - MIT AVATARS
    // ============================================================

    /**
     * Aktualisiert die Anzeige der Gegner mit ihren Avataren.
     * Holt die Spielerliste vom Server und zeigt sie an.
     */
    private void updateGegner() {
        if (view == null) return;

        Platform.runLater(() -> {
            List<SpielerDTO> gegner = new ArrayList<>();

            // Spielerliste vom Server abrufen
            try {
                String response = verbindung.get("/rooms/list");
                if (response != null && !response.isEmpty()) {
                    List<SpielRaumDTO> raeume = Json.fromJsonArray(response, SpielRaumDTO.class);
                    for (SpielRaumDTO raum : raeume) {
                        if (raum.name().equals(raumName) && raum.spielerList() != null) {
                            // Alle Spieler ausser dem aktuellen Spieler hinzufuegen
                            for (SpielerDTO spieler : raum.spielerList()) {
                                if (!spieler.benutzername().equals(aktuellerSpieler.benutzername())) {
                                    gegner.add(spieler);
                                }
                            }
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Fehler beim Laden der Spieler: " + e.getMessage());
                gegner.addAll(getFallbackGegner());
            }

            if (gegner.isEmpty()) {
                gegner.addAll(getFallbackGegner());
            }

            System.out.println("=== GEGNER MIT AVATARS ===");
            for (SpielerDTO g : gegner) {
                System.out.println("  - " + g.benutzername() + " -> Avatar: " + g.avatarPath());
            }
            System.out.println("==========================");

            int kartenProSpieler = 9;
            view.setGegner(gegner, kartenProSpieler);
        });
    }

    /**
     * Fallback-Methode, wenn der Server nicht erreichbar ist.
     * Liefert Standard-Gegner mit Standard-Avataren.
     *
     * @return Liste der Standard-Gegner
     */
    private List<SpielerDTO> getFallbackGegner() {
        List<SpielerDTO> gegner = new ArrayList<>();
        String currentPlayer = aktuellerSpieler != null ? aktuellerSpieler.benutzername() : "";

        // Standard-Avatare fuer verschiedene Spieler
        Map<String, String> defaultAvatars = new HashMap<>();
        defaultAvatars.put("jenner", "/images/Avatars/a1.png");
        defaultAvatars.put("michel", "/images/Avatars/a2.png");
        defaultAvatars.put("Bot_3", "/images/Avatars/bot.png");
        defaultAvatars.put("yann", "/images/Avatars/a3.png");
        defaultAvatars.put("spieler1", "/images/Avatars/a4.png");
        defaultAvatars.put("spieler3", "/images/Avatars/a5.png");
        defaultAvatars.put("spieler4", "/images/Avatars/a6.png");

        for (Map.Entry<String, String> entry : defaultAvatars.entrySet()) {
            if (!entry.getKey().equals(currentPlayer)) {
                gegner.add(new SpielerDTO(entry.getKey(), null, entry.getValue()));
            }
        }
        return gegner;
    }

    // ============================================================
    // KARTEN-KONVERTIERUNG
    // ============================================================

    /**
     * Konvertiert eine Liste von Kartennamen in Karte-Objekte.
     * Verwendet DummyKarte fuer temporaere Darstellung.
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

    // ============================================================
    // KARTENAUSWAHL
    // ============================================================

    /**
     * Wird aufgerufen, wenn der Spieler eine Karte auswaehlt (UI-Event).
     * Speichert die gewaehlte Karte und sendet sie an den Server.
     *
     * @param kartenIndex Der Index der gewaehlten Karte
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

        Platform.runLater(() -> view.markCardAsSelected(kartenIndex));
        sendCardChoice();
    }

    /**
     * Sendet die gewaehlte Karte an den Server.
     * Erstellt ein KartenWahlDTO und sendet es per HTTP-POST.
     */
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

    // ============================================================
    // SPIEL-EREIGNISSE
    // ============================================================

    /**
     * Wird aufgerufen, wenn alle Spieler ihre Karte gewaehlt haben.
     * Zeigt alle gewaehlten Karten in der Auslage an.
     *
     * @param alleKarten Map von Spielername zu Kartenname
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
     * Zeigt die neue Hand des Spielers an.
     *
     * @param neueHand Die neue Hand des Spielers
     * @param runde Die neue Rundennummer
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
     * Zeigt den Gewinner an.
     *
     * @param gewinner Name des Gewinners
     */
    public void onGameEnd(String gewinner) {
        Platform.runLater(() -> {
            view.addChatMessage("System", "Spiel beendet! Gewinner: " + gewinner, "");
            view.disableCards(true);
            view.showInfo("Spiel beendet! Gewinner: " + gewinner);
        });
    }

    // ============================================================
    // UI-UPDATES
    // ============================================================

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

    // ============================================================
    // CHAT & VERLASSEN
    // ============================================================

    /**
     * Sendet eine Chat-Nachricht.
     *
     * @param text Der Nachrichtentext
     */
    public void onSendMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        view.addChatMessage(aktuellerSpieler.benutzername(), text, "Jetzt");
    }

    /**
     * Verlässt das Spiel und schliesst die SpielView.
     */
    public void onLeaveGame() {
        System.out.println("Spiel wird verlassen: " + raumName);
        stopPolling();
        view.close();
    }

    // ============================================================
    // POLLING-STEUERUNG
    // ============================================================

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

    /**
     * Bricht die Kartenauswahl ab.
     * Entfernt die Markierung der ausgewaehlten Karte.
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
