package org.sushi.client.controller;

import javafx.application.Platform;
import javafx.stage.Stage;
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
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Controller fuer die Spielansicht (Client).
 * <p>
 * Diese Klasse ist der zentrale Controller fuer das eigentliche Spielgeschehen
 * auf der Client-Seite. Sie verwaltet den gesamten Spielablauf, einschliesslich:
 * </p>
 * <ul>
 *   <li>Polling des Spielstatus vom Server</li>
 *   <li>Verarbeitung von Spielzustandsaenderungen (WAITING, REVEAL, NEW_ROUND, GAME_END)</li>
 *   <li>Kartenauswahl und -uebertragung an den Server</li>
 *   <li>Timer-Verwaltung fuer Zugbegrenzung</li>
 *   <li>Chat-Kommunikation</li>
 *   <li>Anzeige von Gegnern und deren Kartenanzahl</li>
 * </ul>
 *
 * @author SEP Gruppe 06
 * @version 13.0 - Mit Spielende-Anzeige
 * @see SpielView
 * @see ChatListener
 * @see SpielStatusDTO
 */
public class SpielController implements ChatListener {

    // ============================================================
    // KONSTANTEN
    // ============================================================

    private static final DateTimeFormatter CHAT_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final int POLLING_INTERVAL = 800;
    private static final int MAX_TIMER_SEKUNDEN = 30;

    // ============================================================
    // FELDER
    // ============================================================

    private ClientVerbindung verbindung;
    private ClientSession session;
    private SpielerDTO aktuellerSpieler;
    private String raumName;
    private SpielView view;

    // Spielzustand
    private List<Karte> aktuelleHand;
    private int aktuelleRunde = 1;
    private int aktuellerZug = 1;
    private int eigenePunkte = 0;

    // Kartenauswahl
    private final AtomicBoolean wartetAufServer = new AtomicBoolean(false);
    private String gewaehlteKarte = null;
    private int gewaehlterIndex = -1;

    // Spielphasen
    private boolean isRevealPhase = false;
    private boolean ersteKartenEmpfangen = false;
    private boolean spielBeendet = false;

    // Timer
    private int serverTimerSekunden = MAX_TIMER_SEKUNDEN;
    private Thread pollingThread;
    private final AtomicBoolean running = new AtomicBoolean(true);

    // Chat
    private ChatClientService chatClientService;

    // ============================================================
    // INITIALISIERUNG
    // ============================================================

    /**
     * Initialisiert den SpielController mit allen benoetigten Komponenten.
     * <p>
     * Diese Methode setzt die Verbindung, Session, Spielerinformationen und
     * Raumname. Sie startet ausserdem das Chat-Polling und das Spiel-Polling.
     * </p>
     *
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param session Die ClientSession
     * @param spieler Der aktuell eingeloggte Spieler
     * @param raumName Der Name des Spielraums
     * @param chatClientService Der Chat-Service fuer die Kommunikation
     */
    public void init(ClientVerbindung verbindung, ClientSession session,
                     SpielerDTO spieler, String raumName, ChatClientService chatClientService) {
        this.verbindung = verbindung;
        this.session = session;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.chatClientService = chatClientService;

        if (chatClientService != null) {
            chatClientService.setListener(this);
        }

        startChatPolling();
        startGamePolling();

        System.out.println("=== [CLIENT] SpielController INIT ===");
        System.out.println("Spieler: " + spieler.benutzername());
        System.out.println("Raum: " + raumName);
    }

    /**
     * Setzt die View-Referenz fuer diesen Controller.
     * Aktualisiert die View mit den aktuellen Spielwerten.
     *
     * @param view Die SpielView-Instanz
     */
    public void setView(SpielView view) {
        this.view = view;
        if (view != null) {
            Platform.runLater(() -> {
                view.updateRunde(aktuelleRunde);
                view.updatePunkte(eigenePunkte);
                view.updateTimer(serverTimerSekunden);
            });
        }
    }

    // ============================================================
    // POLLING
    // ============================================================

    /**
     * Startet das Polling fuer Spielstatus-Updates vom Server.
     * <p>
     * Ein separater Thread fragt regelmaessig den aktuellen Spielstatus
     * fuer den Raum ab und verarbeitet die Antwort.
     * </p>
     */
    private void startGamePolling() {
        pollingThread = new Thread(() -> {
            while (running.get()) {
                try {
                    String url = "/spiel/status?raumName=" + raumName +
                            "&spielerName=" + aktuellerSpieler.benutzername();
                    String response = verbindung.get(url);

                    if (response != null && !response.isEmpty()) {
                        verarbeiteServerAntwort(response);
                    }

                    Thread.sleep(POLLING_INTERVAL);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("[CLIENT] Polling Fehler: " + e.getMessage());
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();

        System.out.println("[CLIENT] Polling gestartet fuer Raum: " + raumName);
    }

    /**
     * Verarbeitet die Server-Antwort fuer den Spielstatus.
     * <p>
     * Diese Methode interpretiert den aktuellen Spielzustand und fuehrt
     * die entsprechenden Aktionen aus:
     * <ul>
     *   <li>WAITING - Warten auf Spieleraktionen</li>
     *   <li>REVEAL - Karten werden aufgedeckt</li>
     *   <li>NEW_ROUND - Neue Runde beginnt</li>
     *   <li>GAME_END - Spiel ist beendet</li>
     *   <li>NO_GAME - Kein aktives Spiel</li>
     * </ul>
     * </p>
     *
     * @param response Die JSON-Antwort vom Server
     */
    private void verarbeiteServerAntwort(String response) {
        try {
            SpielStatusDTO status = Json.fromJson(response, SpielStatusDTO.class);
            if (status == null) {
                return;
            }

            String statusStr = status.status();
            System.out.println("[CLIENT] Status: " + statusStr);
            System.out.println("[CLIENT] handKarten: " + status.handKarten());
            System.out.println("[CLIENT] alleKarten: " + status.alleKarten());
            System.out.println("[CLIENT] gewinner: " + status.gewinner());

            // ============================================================
            // NO_GAME
            // ============================================================
            if ("NO_GAME".equals(statusStr)) {
                System.out.println("[CLIENT] Kein aktives Spiel in Raum: " + raumName);
                return;
            }

            // ============================================================
            // TIMER
            // ============================================================
            int timerVomServer = status.timerSekunden();
            if (timerVomServer >= 0 && timerVomServer != serverTimerSekunden) {
                serverTimerSekunden = timerVomServer;
                Platform.runLater(() -> {
                    if (view != null) {
                        view.updateTimerSynchronized(serverTimerSekunden);
                    }
                });
            }

            // ============================================================
            // RUNDE
            // ============================================================
            int neueRunde = status.aktuelleRunde();
            if (neueRunde > 0 && neueRunde != aktuelleRunde) {
                this.aktuelleRunde = neueRunde;
                Platform.runLater(() -> {
                    if (view != null) {
                        view.updateRunde(aktuelleRunde);
                    }
                });
                this.ersteKartenEmpfangen = false;
                this.isRevealPhase = false;
            }

            // ============================================================
            // ZUG
            // ============================================================
            int neuerZug = status.aktuellerZug();
            if (neuerZug > 0 && neuerZug != aktuellerZug) {
                this.aktuellerZug = neuerZug;
                System.out.println("[CLIENT] Zug: " + aktuellerZug);
                this.isRevealPhase = false;
                this.wartetAufServer.set(false);
            }

            // ============================================================
            // PUNKTE
            // ============================================================
            int punkte = status.eigenePunkte();
            if (punkte != eigenePunkte) {
                eigenePunkte = punkte;
                Platform.runLater(() -> {
                    if (view != null) {
                        view.updatePunkte(eigenePunkte);
                    }
                });
            }

            // ============================================================
            // REVEAL
            // ============================================================
            if ("REVEAL".equals(statusStr) ||
                    ("WAITING".equals(statusStr) && status.alleKarten() != null &&
                            !status.alleKarten().isEmpty())) {

                Map<String, String> alleKarten = status.alleKarten();
                System.out.println("[CLIENT] REVEAL DETECTED! Karten: " + alleKarten);

                this.isRevealPhase = true;
                this.wartetAufServer.set(false);

                if (alleKarten != null && !alleKarten.isEmpty()) {
                    Platform.runLater(() -> {
                        if (view != null) {
                            view.clearAuslage();
                            for (Map.Entry<String, String> entry : alleKarten.entrySet()) {
                                String spielerName = entry.getKey();
                                String kartenName = entry.getValue();
                                String typ = getKartenTyp(kartenName);
                                view.addCardToAuslage(spielerName, kartenName, typ);
                            }
                            view.disableCards(true);
                            view.showPassingAnimation();
                        }
                    });

                    new Thread(() -> {
                        try {
                            Thread.sleep(1500);
                            sendeContinueSpiel();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                }
                return;
            }

            // ============================================================
            // GAME_END - SPIEL BEENDET
            // ============================================================
            if ("GAME_END".equals(statusStr)) {
                this.spielBeendet = true;
                this.isRevealPhase = false;

                String gewinner = status.gewinner();
                System.out.println("[CLIENT] SPIEL BEENDET!");
                System.out.println("[CLIENT] GEWINNER: " + gewinner);

                Platform.runLater(() -> {
                    if (view != null) {
                        view.stopTimer();
                        view.disableCards(true);

                        // Grosse Anzeige
                        view.onGameEnd(gewinner);

                        // Chat-Nachricht
                        view.addChatMessage("System", gewinner + " hat das Spiel gewonnen!", "Jetzt");

                        // Dialog mit dem Gewinner
                        String punktemeldung = "SPIEL BEENDET!\n\n";
                        punktemeldung += "Gewinner: " + gewinner + "\n\n";
                        punktemeldung += "Das Spiel ist nach 3 Runden beendet!\n";
                        punktemeldung += "Glueckwunsch an den Gewinner!";

                        view.showInfo(punktemeldung);
                    }
                });

                stopPolling();
                return;
            }

            // ============================================================
            // NEW_ROUND
            // ============================================================
            if ("NEW_ROUND".equals(statusStr)) {
                System.out.println("[CLIENT] NEW_ROUND: Runde " + status.aktuelleRunde());

                this.aktuellerZug = 1;
                this.isRevealPhase = false;
                this.ersteKartenEmpfangen = false;
                this.wartetAufServer.set(false);

                Platform.runLater(() -> {
                    if (view != null) {
                        view.clearAuslage();
                        view.clearHand();
                        view.clearCardSelection();
                        view.resetTimer();
                        view.updateRunde(status.aktuelleRunde());
                        view.hidePassingAnimation();
                    }
                });

                if (status.handKarten() != null && !status.handKarten().isEmpty()) {
                    List<Karte> neueHand = convertStringToKarten(status.handKarten());
                    aktuelleHand = neueHand;
                    Platform.runLater(() -> {
                        if (view != null) {
                            view.updateHand(neueHand);
                            view.disableCards(false);
                            view.hidePassingAnimation();
                        }
                    });
                }
                this.ersteKartenEmpfangen = true;
                return;
            }

            // ============================================================
            // WAITING
            // ============================================================
            if ("WAITING".equals(statusStr)) {
                System.out.println("[CLIENT] WAITING - warte auf Spieler...");

                if (status.handKarten() != null) {
                    List<Karte> hand = convertStringToKarten(status.handKarten());

                    boolean handChanged = true;
                    if (aktuelleHand != null && aktuelleHand.size() == hand.size()) {
                        handChanged = false;
                        for (int i = 0; i < hand.size(); i++) {
                            if (!aktuelleHand.get(i).getName().equals(hand.get(i).getName())) {
                                handChanged = true;
                                break;
                            }
                        }
                    }

                    if (handChanged) {
                        aktuelleHand = hand;
                        ersteKartenEmpfangen = true;
                        System.out.println("[CLIENT] Hand aktualisiert: " + hand.size() + " Karten");
                        System.out.println("   Karten: " + hand);

                        Platform.runLater(() -> {
                            if (view != null) {
                                view.updateHand(hand);
                                view.disableCards(false);
                                view.hidePassingAnimation();
                            }
                        });
                    }
                }

                updateGegner();
                return;
            }

        } catch (Exception e) {
            System.err.println("[CLIENT] Fehler beim Parsen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============================================================
    // CONTINUE SPIEL
    // ============================================================

    /**
     * Sendet eine Continue-Anfrage an den Server, um das Spiel fortzusetzen.
     * <p>
     * Diese Methode wird nach der REVEAL-Phase aufgerufen, um den naechsten
     * Spielzug einzuleiten.
     * </p>
     */
    private void sendeContinueSpiel() {
        System.out.println("[CLIENT] Sende continueSpiel...");
        try {
            String jsonRequest = "{\"raumName\":\"" + raumName +
                    "\", \"spielerName\":\"" + aktuellerSpieler.benutzername() + "\"}";

            String response = verbindung.post("/spiel/continue", jsonRequest);
            System.out.println("[CLIENT] continueSpiel Antwort: " + response);

            this.isRevealPhase = false;
            Platform.runLater(() -> {
                if (view != null) {
                    view.hidePassingAnimation();
                }
            });

        } catch (Exception e) {
            System.err.println("[CLIENT] continueSpiel Fehler: " + e.getMessage());
            this.isRevealPhase = false;
        }
    }

    // ============================================================
    // KARTENAUSWAHL
    // ============================================================

    /**
     * Wird aufgerufen, wenn der Spieler eine Karte auswaehlt.
     * <p>
     * Validiert die Auswahl und sendet die Kartenwahl an den Server.
     * </p>
     *
     * @param kartenIndex Der Index der ausgewaehlten Karte in der Hand
     * @param kartenName Der Name der ausgewaehlten Karte
     */
    public void onCardSelected(int kartenIndex, String kartenName) {
        System.out.println("[CLIENT] onCardSelected: " + kartenName + " (Index: " + kartenIndex + ")");

        if (isRevealPhase) {
            System.out.println("REVEAL-Phase - Kartenwahl nicht erlaubt!");
            if (view != null) {
                view.showInfo("Bitte warten Sie, waehrend die Karten aufgedeckt werden.");
            }
            return;
        }

        if (spielBeendet) {
            System.out.println("Spiel bereits beendet!");
            return;
        }

        if (wartetAufServer.get()) {
            System.out.println("Warte bereits auf Server!");
            return;
        }

        if (aktuelleHand == null || kartenIndex >= aktuelleHand.size() || kartenIndex < 0) {
            System.err.println("Ungueltiger Kartenindex: " + kartenIndex);
            return;
        }

        Karte selectedKarte = aktuelleHand.get(kartenIndex);
        if (selectedKarte == null || !selectedKarte.getName().equals(kartenName)) {
            System.err.println("Karte nicht in der Hand: " + kartenName);
            return;
        }

        gewaehlteKarte = kartenName;
        gewaehlterIndex = kartenIndex;

        Platform.runLater(() -> {
            if (view != null) {
                view.markCardAsSelected(kartenIndex);
            }
        });

        sendCardChoice();
    }

    /**
     * Sendet die ausgewaehlte Karte an den Server.
     * <p>
     * Die Anfrage wird asynchron gesendet und die View wird waehrend der
     * Serververarbeitung deaktiviert.
     * </p>
     */
    private void sendCardChoice() {
        if (gewaehlteKarte == null) {
            System.out.println("Keine Karte zum Senden!");
            return;
        }

        System.out.println("[CLIENT] Sende Kartenwahl: " + gewaehlteKarte);
        System.out.println("   Zug: " + aktuellerZug + ", Runde: " + aktuelleRunde);

        wartetAufServer.set(true);

        Platform.runLater(() -> {
            if (view != null) {
                view.disableCards(true);
            }
        });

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
                System.out.println("[CLIENT] Antwort: " + response);

                Platform.runLater(() -> {
                    if (view != null && gewaehlterIndex >= 0) {
                        view.removeCardFromHand(gewaehlterIndex);
                        if (aktuelleHand != null && gewaehlterIndex < aktuelleHand.size()) {
                            aktuelleHand.remove(gewaehlterIndex);
                        }
                        view.disableCards(false);
                    }
                    wartetAufServer.set(false);
                    gewaehlteKarte = null;
                    gewaehlterIndex = -1;
                });

            } catch (Exception e) {
                System.err.println("[CLIENT] Fehler beim Senden: " + e.getMessage());
                Platform.runLater(() -> {
                    wartetAufServer.set(false);
                    if (view != null) {
                        view.disableCards(false);
                        view.showError("Fehler beim Senden: " + e.getMessage());
                    }
                });
            }
        }).start();
    }

    // ============================================================
    // GEGNER
    // ============================================================

    /**
     * Aktualisiert die Anzeige der Gegner in der View.
     * <p>
     * Laedt die Spielerliste vom Server und zeigt fuer jeden Gegner
     * die Anzahl der verbleibenden Karten an.
     * </p>
     */
    private void updateGegner() {
        if (view == null) {
            return;
        }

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
                System.err.println("Fehler beim Laden der Gegner: " + e.getMessage());
            }

            int kartenProSpieler = aktuelleHand != null ? aktuelleHand.size() : 9;
            view.setGegner(gegner, kartenProSpieler);
        });
    }

    // ============================================================
    // TIMER
    // ============================================================

    /**
     * Wird aufgerufen, wenn der Zug-Timer abgelaufen ist.
     * <p>
     * Waehlt automatisch die erste Karte aus der Hand, falls moeglich.
     * </p>
     */
    public void onTimerExpired() {
        System.out.println("[CLIENT] Timer abgelaufen fuer: " + aktuellerSpieler.benutzername());

        if (isRevealPhase) {
            System.out.println("REVEAL-Phase - keine automatische Wahl");
            return;
        }

        if (spielBeendet) {
            System.out.println("Spiel bereits beendet");
            return;
        }

        if (wartetAufServer.get()) {
            System.out.println("Warte bereits auf Server");
            return;
        }

        if (aktuelleHand != null && !aktuelleHand.isEmpty()) {
            Karte ersteKarte = aktuelleHand.get(0);
            System.out.println("[CLIENT] Automatische Wahl: " + ersteKarte.getName());
            onCardSelected(0, ersteKarte.getName());
        } else {
            System.out.println("Keine Karten fuer automatische Wahl");
        }
    }

    // ============================================================
    // CHAT
    // ============================================================

    /**
     * Startet das Polling fuer Chat-Nachrichten.
     */
    private void startChatPolling() {
        Thread chatPollingThread = new Thread(() -> {
            while (running.get() && !Thread.currentThread().isInterrupted()) {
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

    /**
     * Wird aufgerufen, wenn der Spieler eine Chat-Nachricht sendet.
     *
     * @param text Der Nachrichtentext
     */
    public void onSendMessage(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        String formattedTime = now.format(CHAT_TIME_FORMATTER);

        Message msg = new Message(
                aktuellerSpieler.benutzername(),
                text,
                now,
                raumName
        );

        if (view != null) {
            view.addChatMessage(msg.getSender(), text, formattedTime);
        }

        if (chatClientService != null) {
            chatClientService.sendMessage(msg);
        }
    }

    /**
     * Empfaengt eine Chat-Nachricht vom Server und zeigt sie in der View an.
     *
     * @param msg Die empfangene Nachricht
     */
    @Override
    public void onChatMessageReceived(Message msg) {
        Platform.runLater(() -> {
            if (view != null && msg != null) {
                String timestamp = msg.getTimestamp() != null ?
                        LocalDateTime.parse(msg.getTimestamp()).format(CHAT_TIME_FORMATTER) : "Jetzt";
                view.addChatMessage(msg.getSender(), msg.getText(), timestamp);
            }
        });
    }

    // ============================================================
    // LEBENSZYKLUS
    // ============================================================

    /**
     * Wird aufgerufen, wenn der Spieler das Spiel verlaesst.
     * Stoppt das Polling und kehrt zur Lobby zurueck.
     */
    public void onLeaveGame() {
        System.out.println("[CLIENT] Spiel wird verlassen: " + raumName);
        stopPolling();

        // Server benachrichtigen
        new Thread(() -> {
            try {
                String leaveDTO = String.format("{\"raumName\":\"%s\", \"benutzername\":\"%s\"}", raumName, session.getBenutzername());
                verbindung.post("/rooms/leave", leaveDTO);
            } catch (Exception e) {
                System.err.println("[CLIENT] Fehler beim Abmelden vom Server: " + e.getMessage());
            }
        }).start();

        if (view != null) {
            Platform.runLater(() -> {
                try {
                    Stage stage = view.getStage();

                    // SpielerDTO erstellen oder vervollstaendigen
                    org.sushi.shared.dto.SpielerDTO spielerDTO = new org.sushi.shared.dto.SpielerDTO(
                            session.getBenutzername(),
                            org.sushi.shared.enums.SpielerStatus.ONLINE
                    );

                    LobbyController lobbyController = new LobbyController(
                            verbindung,
                            spielerDTO,
                            null,
                            session
                    );

                    new org.sushi.client.gui.LobbyView(stage, spielerDTO, lobbyController);
                    System.out.println("[CLIENT] Zurueck zur Lobby navigiert.");
                } catch (Exception e) {
                    e.printStackTrace();
                    view.close();
                }
            });
        }
    }

    /**
     * Stoppt das Polling fuer Spielstatus-Updates.
     */
    public void stopPolling() {
        running.set(false);
        if (pollingThread != null) {
            pollingThread.interrupt();
            try {
                pollingThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("[CLIENT] Polling gestoppt fuer Raum: " + raumName);
    }

    // ============================================================
    // HILFSMETHODEN
    // ============================================================

    /**
     * Konvertiert eine Liste von Kartennamen in eine Liste von Karte-Objekten.
     *
     * @param kartenNamen Die Liste der Kartennamen
     * @return Die Liste der Karte-Objekte
     */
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

    /**
     * Bestimmt den Kartentyp anhand des Kartennamens.
     *
     * @param kartenName Der Name der Karte
     * @return Der Kartentyp als String
     */
    private String getKartenTyp(String kartenName) {
        if (kartenName == null) return "karte";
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

    // ============================================================
    // GETTER
    // ============================================================

    /**
     * Gibt die aktuelle Runde zurueck.
     *
     * @return Die aktuelle Runde
     */
    public int getAktuelleRunde() { return aktuelleRunde; }

    /**
     * Gibt den aktuellen Zug zurueck.
     *
     * @return Der aktuelle Zug
     */
    public int getAktuellerZug() { return aktuellerZug; }

    /**
     * Gibt die aktuelle Hand des Spielers zurueck.
     *
     * @return Die Liste der Karten in der Hand
     */
    public List<Karte> getAktuelleHand() { return aktuelleHand; }

    /**
     * Prueft, ob die REVEAL-Phase aktiv ist.
     *
     * @return true, wenn die REVEAL-Phase aktiv ist
     */
    public boolean isRevealPhase() { return isRevealPhase; }

    /**
     * Prueft, ob das Spiel beendet ist.
     *
     * @return true, wenn das Spiel beendet ist
     */
    public boolean isSpielBeendet() { return spielBeendet; }

    /**
     * Prueft, ob der Client auf eine Serverantwort wartet.
     *
     * @return true, wenn auf den Server gewartet wird
     */
    public boolean isWartetAufServer() { return wartetAufServer.get(); }
}