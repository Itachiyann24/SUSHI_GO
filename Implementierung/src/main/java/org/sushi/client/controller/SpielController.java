package org.sushi.client.controller;

import javafx.application.Platform;
import org.sushi.client.event.ChatListener;
import org.sushi.client.gui.SpielView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.KartenWahlDTO;
import org.sushi.shared.dto.SpielRaumDTO;
import org.sushi.shared.dto.SpielStatusDTO;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.messages.Message;
import org.sushi.shared.model.DummyKarte;
import org.sushi.shared.model.Karte;
import org.sushi.util.Json;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller fuer die Spielansicht (Client).
 * Verwaltet die Spiel-Logik auf Client-Seite.
 * Verbindet die UI mit dem Server ueber HTTP.
 *
 * Chat zeigt NUR Nachrichten zwischen Spielern an (gemäß Pflichtenheft /LF60/).
 * Systemnachrichten werden nicht im Chat angezeigt.
 *
 * @author SEP Gruppe 06
 * @version 7.3 - Chat nur für Spieler-Kommunikation
 */
public class SpielController implements ChatListener {

    // ============================================================
    // FELDER
    // ============================================================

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
    private int serverTimerSekunden = 30;
    private boolean timerSynchronized = false;
    private ChatClientService chatClientService;

    /** Flag, ob die ersten Karten bereits empfangen wurden */
    private boolean ersteKartenEmpfangen = false;

    /** Flag, um mehrfache continue-Aufrufe zu verhindern */
    private boolean continueInProgress = false;

    /**
     * Flag, um zu verhindern, dass während der REVEAL-Phase Karten gesendet werden.
     * Wichtig: Der Client darf während REVEAL keine Karten wählen!
     */
    private boolean isRevealPhase = false;

    /** Formatierer für Chat-Timestamps */
    private static final DateTimeFormatter CHAT_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    // ============================================================
    // OEFFENTLICHE METHODEN
    // ============================================================

    public void init(ClientVerbindung verbindung, ClientSession session,
                     SpielerDTO spieler, String raumName, ChatClientService chatClientService) {
        this.verbindung = verbindung;
        this.session = session;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.serverTimerSekunden = 30;
        this.ersteKartenEmpfangen = false;
        this.chatClientService = chatClientService;
        this.continueInProgress = false;
        this.isRevealPhase = false;
        chatClientService.setListener(this);
        startChatPolling();
        starteSpielPolling();
        System.out.println("=== SpielController INIT ===");
        System.out.println("Spieler: " + spieler.benutzername());
        System.out.println("Raum: " + raumName);
        System.out.println("Initialer Zug: " + this.aktuellerZug);
    }

    public void setView(SpielView view) {
        this.view = view;
    }

    // ============================================================
    // POLLING
    // ============================================================

    private void starteSpielPolling() {
        pollingThread = new Thread(() -> {
            while (running) {
                try {
                    // Intervall anpassen: Bei REVEAL oder wenn Timer < 5s, schneller poll
                    int interval = (serverTimerSekunden <= 5 && serverTimerSekunden > 0) ? 200 : 800;
                    // Wenn REVEAL-Phase, schneller poll
                    if (isRevealPhase) {
                        interval = 300;
                    }

                    String url = "/spiel/status?raumName=" + raumName +
                            "&spielerName=" + aktuellerSpieler.benutzername();
                    String response = verbindung.get(url);
                    if (response != null && !response.isEmpty()) {
                        verarbeiteServerAntwort(response);
                    }

                    Thread.sleep(interval);
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    System.err.println("Polling Fehler: " + e.getMessage());
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
        System.out.println("Polling gestartet fuer Raum: " + raumName);
    }

    /**
     * Verarbeitet die Server-Antwort und aktualisiert die UI.
     * System-Nachrichten werden NICHT im Chat angezeigt (gemäß Pflichtenheft /LF60/).
     */
    private void verarbeiteServerAntwort(String response) {
        try {
            SpielStatusDTO status = Json.fromJson(response, SpielStatusDTO.class);
            if (status == null) {
                System.out.println("Kein gueltiger Spielstatus empfangen");
                return;
            }

            String statusStr = status.status();

            // ============================================================
            // Timer synchronisieren
            // ============================================================
            int timerVomServer = status.timerSekunden();
            if (timerVomServer >= 0 && timerVomServer != serverTimerSekunden) {
                serverTimerSekunden = timerVomServer;
                System.out.println("Timer vom Server: " + serverTimerSekunden + "s");
                if (view != null) {
                    Platform.runLater(() -> view.updateTimerSynchronized(serverTimerSekunden));
                }
            }

            // ============================================================
            // Aktueller Zug vom Server übernehmen
            // ============================================================
            int neuerZug = status.aktuellerZug();
            if (neuerZug > 0 && neuerZug != aktuellerZug) {
                System.out.println("🔄 Client: Zug aktualisiert: " + this.aktuellerZug + " -> " + neuerZug);
                this.aktuellerZug = neuerZug;
            }

            // ============================================================
            // 1. REVEAL - Karten aufdecken (KEINE Chat-Nachricht)
            // ============================================================
            if ("REVEAL".equals(statusStr) ||
                    ("WAITING".equals(statusStr) && status.alleKarten() != null && !status.alleKarten().isEmpty())) {

                Map<String, String> alleKarten = status.alleKarten();
                System.out.println("🎴 REVEAL DETECTED! Zug: " + this.aktuellerZug + ", Karten: " + alleKarten);

                this.isRevealPhase = true;

                if (alleKarten != null && !alleKarten.isEmpty()) {
                    Platform.runLater(() -> {
                        if (view != null) {
                            view.clearAuslage();
                            view.pauseTimer();

                            for (Map.Entry<String, String> entry : alleKarten.entrySet()) {
                                String spielerName = entry.getKey();
                                String kartenName = entry.getValue();
                                String typ = getKartenTyp(kartenName);
                                view.addCardToAuslage(spielerName, kartenName, typ);
                                System.out.println("  Karte in Auslage: " + spielerName + " -> " + kartenName);
                            }

                            // ❌ KEINE Chat-Nachricht - nur UI-Update
                            view.disableCards(true);
                        }
                    });

                    if (!continueInProgress) {
                        continueInProgress = true;
                        new Thread(() -> {
                            try {
                                Thread.sleep(1500);
                                sendeContinueSpiel();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }).start();
                    }
                } else {
                    System.out.println("REVEAL aber alleKarten ist leer!");
                }
                return;
            }

            // ============================================================
            // REVEAL-Phase beenden (wenn vorbei)
            // ============================================================
            if (!"REVEAL".equals(statusStr) && isRevealPhase) {
                this.isRevealPhase = false;
                System.out.println("REVEAL-Phase beendet");
            }

            // ============================================================
            // 2. GAME_END - Spiel beendet (Nur Gewinner im Chat)
            // ============================================================
            if ("GAME_END".equals(statusStr)) {
                Platform.runLater(() -> {
                    if (view != null) {
                        view.stopTimer();
                        String gewinner = status.gewinner();
                        if (gewinner != null) {
                            // ✅ Nur Gewinner-Nachricht im Chat
                            view.addChatMessage("System", "🏆 " + gewinner + " hat gewonnen!", "Jetzt");
                            view.showInfo("Spiel beendet! Gewinner: " + gewinner);
                        }
                        view.disableCards(true);
                    }
                });
                return;
            }

            // ============================================================
            // 3. NEW_ROUND - Neue Runde (KEINE Chat-Nachricht)
            // ============================================================
            if ("NEW_ROUND".equals(statusStr)) {
                System.out.println("🔄 NEW_ROUND: Starte neue Runde");

                this.aktuellerZug = 1;
                this.isRevealPhase = false;
                this.ersteKartenEmpfangen = false;
                System.out.println("Zug fuer neue Runde auf 1 zurueckgesetzt");

                Platform.runLater(() -> {
                    if (view != null) {
                        view.clearAuslage();
                        view.clearHand();
                        view.clearCardSelection();
                        view.resetTimer();
                        // ❌ KEINE Chat-Nachricht für neue Runde
                    }
                });

                if (status.handKarten() != null && !status.handKarten().isEmpty()) {
                    List<Karte> neueHand = convertStringToKarten(status.handKarten());
                    aktuelleHand = neueHand;

                    Platform.runLater(() -> {
                        if (view != null) {
                            view.updateHand(neueHand);
                            view.updateRunde(status.aktuelleRunde());
                            view.disableCards(false);
                            System.out.println("Neue Runde: Karten erhalten: " + neueHand.size());
                        }
                    });
                }
                this.ersteKartenEmpfangen = true;
                return;
            }

            // ============================================================
            // 4. WAITING - Warten auf Spieler (KEINE Chat-Nachricht)
            // ============================================================
            if ("WAITING".equals(statusStr)) {
                Platform.runLater(() -> {
                    if (view != null) {
                        view.timerRunning = true;

                        if (!ersteKartenEmpfangen) {
                            if (status.handKarten() != null && !status.handKarten().isEmpty()) {
                                List<Karte> hand = convertStringToKarten(status.handKarten());
                                aktuelleHand = hand;
                                ersteKartenEmpfangen = true;
                                view.updateHand(hand);
                                view.disableCards(false);
                                // ❌ KEINE Chat-Nachricht für Karten erhalten
                                System.out.println("Erste Karten angezeigt: " + hand.size());
                            }
                        } else {
                            System.out.println("Karten bereits angezeigt, keine Aktualisierung");
                        }

                        view.disableCards(false);
                    }
                });

                updateGegner();

                if (status.aktuelleRunde() > 0 && status.aktuelleRunde() != aktuelleRunde) {
                    aktuelleRunde = status.aktuelleRunde();
                    Platform.runLater(() -> {
                        if (view != null) {
                            view.updateRunde(aktuelleRunde);
                        }
                    });
                }

                return;
            }

            // ============================================================
            // 5. NO_GAME - Kein Spiel
            // ============================================================
            if ("NO_GAME".equals(statusStr)) {
                System.out.println("Kein aktives Spiel in Raum: " + raumName);
                return;
            }

        } catch (Exception e) {
            System.err.println("Fehler beim Parsen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============================================================
    // CONTINUE SPIEL
    // ============================================================

    private void sendeContinueSpiel() {
        System.out.println("📤 Sende continueSpiel Anfrage an Server...");

        try {
            String jsonRequest = "{\"raumName\":\"" + raumName +
                    "\", \"spielerName\":\"" + aktuellerSpieler.benutzername() + "\"}";

            String response = verbindung.post("/spiel/continue", jsonRequest);
            System.out.println("📥 ContinueSpiel Antwort: " + response);

            continueInProgress = false;
            this.isRevealPhase = false;
            System.out.println("REVEAL-Phase beendet, WAITING-Phase gestartet");

        } catch (Exception e) {
            System.err.println("Fehler beim Senden von continueSpiel: " + e.getMessage());
            e.printStackTrace();
            continueInProgress = false;
            this.isRevealPhase = false;
            // ❌ KEINE Chat-Nachricht für Fehler
        }
    }

    // ============================================================
    // GEGNER
    // ============================================================

    private void updateGegner() {
        if (view == null) return;

        Platform.runLater(() -> {
            List<SpielerDTO> gegner = new ArrayList<>();

            try {
                String response = verbindung.get("/rooms/list");
                if (response != null && !response.isEmpty()) {
                    List<SpielRaumDTO> raeume = Json.fromJsonArray(response, SpielRaumDTO.class);
                    for (SpielRaumDTO raum : raeume) {
                        if (raum.name().equals(raumName) && raum.spielerList() != null) {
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

            int kartenProSpieler = aktuelleHand != null ? aktuelleHand.size() : 9;
            view.setGegner(gegner, kartenProSpieler);
        });
    }

    private List<SpielerDTO> getFallbackGegner() {
        List<SpielerDTO> gegner = new ArrayList<>();
        String currentPlayer = aktuellerSpieler != null ? aktuellerSpieler.benutzername() : "";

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

    private List<Karte> convertStringToKarten(List<String> kartenNamen) {
        List<Karte> karten = new ArrayList<>();
        if (kartenNamen == null) {
            return karten;
        }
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

    // ============================================================
    // KARTENAUSWAHL
    // ============================================================

    public void onCardSelected(int kartenIndex, String kartenName) {
        System.out.println("🖱️ onCardSelected: " + kartenName + " (Index: " + kartenIndex + ")");

        if (isRevealPhase) {
            System.out.println("⚠️ REVEAL-Phase - Kartenwahl nicht erlaubt!");
            return;
        }

        if (wartetAufServer) {
            return;
        }

        if (aktuelleHand == null || kartenIndex >= aktuelleHand.size()) {
            System.err.println("Ungültiger Kartenindex: " + kartenIndex);
            return;
        }

        System.out.println("✅ Karte gewaehlt: " + kartenName + " (Zug: " + this.aktuellerZug + ")");
        gewaehlteKarte = kartenName;
        gewaehlterIndex = kartenIndex;

        if (view != null) {
            Platform.runLater(() -> view.markCardAsSelected(kartenIndex));
        }
        sendCardChoice();
    }

    private void sendCardChoice() {
        if (gewaehlteKarte == null) {
            System.out.println("Keine Karte zum Senden!");
            return;
        }

        System.out.println("📤 Sende Kartenwahl an Server: " + gewaehlteKarte);
        System.out.println("📊 Aktueller Zug: " + this.aktuellerZug);

        wartetAufServer = true;
        if (view != null) {
            Platform.runLater(() -> view.disableCards(true));
        }

        KartenWahlDTO dto = new KartenWahlDTO(
                raumName,
                aktuellerSpieler.benutzername(),
                gewaehlterIndex,
                gewaehlteKarte,
                aktuelleRunde,
                this.aktuellerZug
        );

        String jsonRequest = Json.toJson(dto);
        System.out.println("📦 JSON Request: " + jsonRequest);

        new Thread(() -> {
            try {
                String response = verbindung.post("/spiel/waehleKarte", jsonRequest);
                System.out.println("📥 Kartenwahl Antwort: " + response);

                Platform.runLater(() -> {
                    if (view != null && gewaehlterIndex >= 0) {
                        view.removeCardFromHand(gewaehlterIndex);
                        // ❌ KEINE Chat-Nachricht für Kartenwahl
                    }
                    wartetAufServer = false;
                    if (view != null) {
                        view.disableCards(false);
                    }
                    gewaehlteKarte = null;
                    gewaehlterIndex = -1;
                });

            } catch (Exception e) {
                System.err.println("Fehler beim Senden der Karte: " + e.getMessage());
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (view != null) {
                        view.showError("Fehler beim Senden der Karte: " + e.getMessage());
                    }
                    wartetAufServer = false;
                    if (view != null) {
                        view.disableCards(false);
                    }
                });
            }
        }).start();
    }

    // ============================================================
    // TIMER-EXPIRATION
    // ============================================================

    public void onTimerExpired() {
        System.out.println("⏰ Timer abgelaufen! Automatische Kartenwahl fuer: " +
                aktuellerSpieler.benutzername());

        if (isRevealPhase) {
            System.out.println("⚠️ REVEAL-Phase - keine automatische Wahl");
            return;
        }

        if (gewaehlteKarte == null && aktuelleHand != null && !aktuelleHand.isEmpty()) {
            Karte ersteKarte = aktuelleHand.get(0);
            int index = 0;

            System.out.println("🤖 Automatische Wahl: " + ersteKarte.getName());

            Platform.runLater(() -> {
                if (view != null) {
                    view.markCardAsSelected(index);
                    // ❌ KEINE Chat-Nachricht für automatische Wahl
                }
            });

            gewaehlteKarte = ersteKarte.getName();
            gewaehlterIndex = index;
            sendCardChoice();
        } else if (gewaehlteKarte != null) {
            sendCardChoice();
        } else {
            System.out.println("Keine Karten mehr in der Hand!");
        }
    }

    // ============================================================
    // SPIEL-EVENTS
    // ============================================================

    public void onNewRound(List<Karte> neueHand, int runde) {
        Platform.runLater(() -> {
            System.out.println("🔄 Neue Runde: " + runde);
            System.out.println("Karten in der Hand: " + (neueHand != null ? neueHand.size() : 0));

            this.aktuelleHand = neueHand;
            this.aktuelleRunde = runde;
            this.aktuellerZug = 1;
            this.wartetAufServer = false;
            this.gewaehlteKarte = null;
            this.gewaehlterIndex = -1;
            this.isRevealPhase = false;

            if (view != null) {
                view.clearHand();
                view.clearAuslage();
                view.updateRunde(runde);
                view.updateTimer(30);
            }

            if (neueHand != null && !neueHand.isEmpty()) {
                for (int i = 0; i < neueHand.size(); i++) {
                    Karte karte = neueHand.get(i);
                    final int index = i;
                    String name = karte.getName();
                    String typ = getKartenTyp(name);
                    int wert = getKartenWert(karte);

                    System.out.println("  Karte " + i + ": " + name);
                    view.addCardToHand(name, typ, wert, () -> onCardSelected(index, name));
                }
                view.setKartenAnzahl(neueHand.size());
            } else {
                System.out.println("neueHand ist leer oder null!");
            }

            if (view != null) {
                // ❌ KEINE Chat-Nachricht für neue Runde
                view.disableCards(false);
            }
        });
    }

    public void onGameEnd(String gewinner) {
        Platform.runLater(() -> {
            if (view != null) {
                // ✅ Nur Gewinner im Chat
                view.addChatMessage("System", "🏆 " + gewinner + " hat gewonnen!", "Jetzt");
                view.disableCards(true);
                view.showInfo("🏆 Spiel beendet. Gewinner: " + gewinner);
            }
        });
    }

    // ============================================================
    // UI-UPDATES
    // ============================================================

    public void updatePunkte(int punkte) {
        if (view != null) {
            Platform.runLater(() -> view.updatePunkte(punkte));
        }
    }

    public void updateRunde(int runde) {
        if (view != null) {
            Platform.runLater(() -> view.updateRunde(runde));
        }
    }

    public void updateTimer(int sekunden) {
        this.serverTimerSekunden = sekunden;
        if (view != null) {
            Platform.runLater(() -> view.updateTimerSynchronized(sekunden));
        }
    }

    // ============================================================
    // CHAT - NUR FÜR SPIELER-KOMMUNIKATION (gemäß Pflichtenheft /LF60/)
    // ============================================================

    /**
     * Sendet eine Chat-Nachricht an den Server.
     *
     * @param text Der Nachrichtentext
     */
    public void onSendMessage(String text) {
        if (text == null || text.trim().isEmpty()) return;
        if (view != null) {
            LocalDateTime now = LocalDateTime.now();
            String formattedTime = now.format(CHAT_TIME_FORMATTER);

            // ✅ CORRECTION : Passer LocalDateTime, pas String
            Message msg = new Message(
                    aktuellerSpieler.benutzername(),
                    text,
                    now,  // ← LocalDateTime, pas timestampStr
                    raumName
            );

            view.addChatMessage(msg.getSender(), text, formattedTime);
            chatClientService.sendMessage(msg);
        }
    }

    /**
     * Empfängt eine Chat-Nachricht vom Server.
     *
     * @param msg Die empfangene Nachricht
     */
    @Override
    public void onChatMessageReceived(Message msg) {
        Platform.runLater(() -> {
            if (view != null) {
                String timestamp = msg.getTimestamp();
                if (timestamp == null || timestamp.isEmpty()) {
                    timestamp = "Jetzt";
                }
                view.addChatMessage(msg.getSender(), msg.getText(), timestamp);
            }
        });
    }

    private void startChatPolling() {
        Thread chatPollingThread = new Thread(() -> {
            while (running && !Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(500);
                    if (chatClientService != null) {
                        Platform.runLater(() -> chatClientService.fetchLastMessage());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        chatPollingThread.setDaemon(true);
        chatPollingThread.start();
    }

    public void onLeaveGame() {
        System.out.println("🚪 Spiel wird verlassen: " + raumName);
        stopPolling();
        if (view != null) {
            view.close();
        }
    }

    // ============================================================
    // POLLING-STEUERUNG
    // ============================================================

    public void stopPolling() {
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
            try {
                pollingThread.join(1000);
            } catch (InterruptedException e) {
                // Ignorieren
            }
        }
        System.out.println("Polling gestoppt fuer Raum: " + raumName);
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

    // ============================================================
    // GETTER
    // ============================================================

    public int getAktuelleRunde() {
        return aktuelleRunde;
    }

    public int getAktuellerZug() {
        return aktuellerZug;
    }

    public List<Karte> getAktuelleHand() {
        return aktuelleHand;
    }

    public int getServerTimerSekunden() {
        return serverTimerSekunden;
    }

    public boolean isRevealPhase() {
        return isRevealPhase;
    }
}