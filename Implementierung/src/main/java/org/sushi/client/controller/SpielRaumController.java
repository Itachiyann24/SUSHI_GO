package org.sushi.client.controller;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.sushi.client.event.ChatMessageReceivedEvent;
import org.sushi.client.event.ClientEventBus;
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

/**
 * Controller fuer den Spielraum (SpielRaum).
 * <p>
 * Diese Klasse ist der zentrale Controller fuer die Spielraum-Ansicht.
 * Sie verwaltet alle Aspekte des aktiven Spiels, einschliesslich:
 * </p>
 * <ul>
 *   <li>Chat-Kommunikation zwischen Spielern</li>
 *   <li>Spielstatus-Polling und -Verarbeitung</li>
 *   <li>Kartenauswahl und -uebertragung an den Server</li>
 *   <li>Timer-Verwaltung fuer Zugbegrenzung</li>
 *   <li>Anzeige der eigenen Hand und der Auslage</li>
 *   <li>Gegneranzeige</li>
 * </ul>
 *
 * @author SEP Gruppe 06
 * @version 9.2 - Mit bouton de test
 * @see SpielController
 * @see ChatClientService
 * @see SpielStatusDTO
 */
public class SpielRaumController {

    // ============================================================
    // FXML FELDER - Chat
    // ============================================================

    @FXML
    private Button sendButton;
    @FXML
    private TextField messageField;
    @FXML
    private Button quit;
    @FXML
    private Button logoutButton;
    @FXML
    private VBox messagesBox;
    @FXML
    private ScrollPane scrollPane;
    @FXML
    private Label timerLabel;

    // ============================================================
    // FXML FELDER - Jeu
    // ============================================================

    @FXML
    private Label rundeLabel;
    @FXML
    private Label punkteLabel;
    @FXML
    private HBox handKartenBox;
    @FXML
    private HBox gegnerBox;
    @FXML
    private FlowPane auslageBox;
    @FXML
    private Label kartenAnzahlLabel;
    @FXML
    private ProgressIndicator timerProgress;

    // ============================================================
    // FELDER - Jeu
    // ============================================================

    private ClientVerbindung verbindung;
    private ClientSession session;
    private SpielerDTO aktuellerSpieler;
    private String raumName;
    private List<Karte> aktuelleHand;
    private int aktuelleRunde = 1;
    private int aktuellerZug = 1;
    private boolean wartetAufServer = false;
    private String gewaehlteKarte = null;
    private int gewaehlterIndex = -1;
    private boolean isRevealPhase = false;
    private boolean ersteKartenEmpfangen = false;
    private int serverTimerSekunden = 30;
    private Thread pollingThread;
    private volatile boolean running = true;
    private ChatClientService chatClientService;
    private ClientEventBus eventBus;

    // ============================================================
    // FELDER - Chat
    // ============================================================

    private Timeline timer;
    private int remainingSeconds;
    private String roomId;
    private Thread chatPollingThread;

    private static final DateTimeFormatter CHAT_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    // ============================================================
    // CACHE
    // ============================================================

    private static final Map<String, Image> imageCache = new HashMap<>();

    // ============================================================
    // INITIALISIERUNG
    // ============================================================

    /**
     * Wird automatisch nach dem Laden der FXML-Datei aufgerufen.
     * <p>
     * Initialisiert die UI-Komponenten, richtet Event-Handler ein
     * und startet den Timer.
     * </p>
     */
    @FXML
    public void initialize() {
        System.out.println("=== [SpielRaum] SpielRaumController INIT ===");

        System.out.println("[SpielRaum] Pruefung der FXML-Komponenten:");
        System.out.println("   - auslageBox: " + (auslageBox != null ? "OK" : "NULL"));
        System.out.println("   - handKartenBox: " + (handKartenBox != null ? "OK" : "NULL"));
        System.out.println("   - rundeLabel: " + (rundeLabel != null ? "OK" : "NULL"));
        System.out.println("   - punkteLabel: " + (punkteLabel != null ? "OK" : "NULL"));
        System.out.println("   - kartenAnzahlLabel: " + (kartenAnzahlLabel != null ? "OK" : "NULL"));
        System.out.println("   - timerProgress: " + (timerProgress != null ? "OK" : "NULL"));

        if (auslageBox == null) {
            System.err.println("[SpielRaum] auslageBox ist NULL! FXML pruefen!");
        }

        sendButton.setOnAction(this::handleClickSend);
        quit.setOnAction(this::handleClickQuit);
        messageField.setOnAction(this::handleClickSend);
        startTimer(30);
    }

    /**
     * Initialisiert den SpielRaumController mit allen benoetigten Komponenten.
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
     * @param eventBus Der Event-Bus fuer die Ereigniskommunikation
     */
    public void init(ClientVerbindung verbindung, ClientSession session,
                     SpielerDTO spieler, String raumName,
                     ChatClientService chatClientService, ClientEventBus eventBus) {

        System.out.println("[SpielRaum] init() wurde aufgerufen!");
        this.verbindung = verbindung;
        this.session = session;
        this.aktuellerSpieler = spieler;
        this.raumName = raumName;
        this.chatClientService = chatClientService;
        this.eventBus = eventBus;
        this.roomId = raumName;

        System.out.println("[SpielRaum] Session: " + session.getBenutzername());
        System.out.println("[SpielRaum] RoomId: " + roomId);
        System.out.println("[SpielRaum] verbindung: " + (verbindung != null ? "nicht null" : "NULL"));
        System.out.println("[SpielRaum] verbindung.getBaseUrl(): " + (verbindung != null ? verbindung.getBaseUrl() : "NULL"));

        eventBus.subscribe(ChatMessageReceivedEvent.class, event -> {
            Platform.runLater(() -> {
                addMessageLeft(
                        "[ " + LocalDateTime.parse(event.getTimestamp())
                                .format(CHAT_TIME_FORMATTER) + " ]\n" +
                                event.getSender() + ":\n" +
                                event.getText()
                );
            });
        });

        startChatPolling();
        startGamePolling();
    }

    // ============================================================
    // 1. GESTION DU JEU
    // ============================================================

    /**
     * Startet das Polling fuer Spielstatus-Updates vom Server.
     * <p>
     * Ein separater Thread fragt regelmaessig den aktuellen Spielstatus
     * fuer den Raum ab und verarbeitet die Antwort.
     * </p>
     */
    private void startGamePolling() {
        System.out.println("[SpielRaum] startGamePolling()");
        pollingThread = new Thread(() -> {
            while (running) {
                try {
                    String url = "/spiel/status?raumName=" + raumName +
                            "&spielerName=" + aktuellerSpieler.benutzername();
                    String response = verbindung.get(url);
                    if (response != null && !response.isEmpty()) {
                        verarbeiteServerAntwort(response);
                    }
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    System.err.println("[SpielRaum] Polling Fehler: " + e.getMessage());
                }
            }
        });
        pollingThread.setDaemon(true);
        pollingThread.start();
        System.out.println("[SpielRaum] Polling gestartet");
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
            if (status == null) return;

            String statusStr = status.status();
            System.out.println("[SpielRaum] Status: " + statusStr);
            System.out.println("   alleKarten: " + status.alleKarten());
            System.out.println("   handKarten: " + status.handKarten());

            // Timer
            int timerVomServer = status.timerSekunden();
            if (timerVomServer >= 0 && timerVomServer != serverTimerSekunden) {
                serverTimerSekunden = timerVomServer;
                Platform.runLater(() -> updateTimer(serverTimerSekunden));
            }

            // Zug
            int neuerZug = status.aktuellerZug();
            if (neuerZug > 0 && neuerZug != aktuellerZug) {
                this.aktuellerZug = neuerZug;
                System.out.println("[SpielRaum] Zug aktualisiert: " + aktuellerZug);
            }

            // REVEAL
            if ("REVEAL".equals(statusStr) ||
                    ("WAITING".equals(statusStr) && status.alleKarten() != null && !status.alleKarten().isEmpty())) {

                Map<String, String> alleKarten = status.alleKarten();
                System.out.println("[SpielRaum] REVEAL DETECTED!");
                System.out.println("   alleKarten: " + alleKarten);
                System.out.println("   auslageBox = " + (auslageBox != null ? "nicht null" : "NULL"));

                this.isRevealPhase = true;

                if (alleKarten != null && !alleKarten.isEmpty()) {
                    System.out.println("   " + alleKarten.size() + " Karten anzuzeigen");
                    Platform.runLater(() -> {
                        if (auslageBox != null) {
                            auslageBox.getChildren().clear();
                            for (Map.Entry<String, String> entry : alleKarten.entrySet()) {
                                String spielerName = entry.getKey();
                                String kartenName = entry.getValue();
                                String typ = getKartenTypFromName(kartenName);
                                addCardToAuslage(spielerName, kartenName, typ);
                            }
                            System.out.println("   Auslage hat " + auslageBox.getChildren().size() + " Karten");
                        }
                        disableCards(true);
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

            // GAME_END
            if ("GAME_END".equals(statusStr)) {
                System.out.println("[SpielRaum] GAME_END");
                Platform.runLater(() -> {
                    String gewinner = status.gewinner();
                    if (gewinner != null) {
                        showInfo(gewinner + " hat gewonnen!");
                    }
                    disableCards(true);
                });
                return;
            }

            // NEW_ROUND
            if ("NEW_ROUND".equals(statusStr)) {
                System.out.println("[SpielRaum] NEW_ROUND");
                this.aktuellerZug = 1;
                this.isRevealPhase = false;
                this.ersteKartenEmpfangen = false;

                Platform.runLater(() -> {
                    if (auslageBox != null) auslageBox.getChildren().clear();
                    handKartenBox.getChildren().clear();
                    resetTimer();
                    updateRunde(status.aktuelleRunde());
                });

                if (status.handKarten() != null && !status.handKarten().isEmpty()) {
                    List<Karte> neueHand = convertStringToKarten(status.handKarten());
                    aktuelleHand = neueHand;
                    Platform.runLater(() -> {
                        updateHand(neueHand);
                        updateRunde(status.aktuelleRunde());
                        disableCards(false);
                    });
                }
                this.ersteKartenEmpfangen = true;
                return;
            }

            // WAITING
            if ("WAITING".equals(statusStr)) {
                Platform.runLater(() -> {
                    if (!ersteKartenEmpfangen) {
                        if (status.handKarten() != null && !status.handKarten().isEmpty()) {
                            List<Karte> hand = convertStringToKarten(status.handKarten());
                            aktuelleHand = hand;
                            ersteKartenEmpfangen = true;
                            updateHand(hand);
                            disableCards(false);
                            System.out.println("[SpielRaum] Erste Karten: " + hand.size());
                        }
                    }
                    disableCards(false);
                });

                updateGegner();

                if (status.aktuelleRunde() > 0 && status.aktuelleRunde() != aktuelleRunde) {
                    aktuelleRunde = status.aktuelleRunde();
                    Platform.runLater(() -> updateRunde(aktuelleRunde));
                }
                return;
            }

            // NO_GAME
            if ("NO_GAME".equals(statusStr)) {
                System.out.println("[SpielRaum] Kein aktives Spiel");
                return;
            }

        } catch (Exception e) {
            System.err.println("[SpielRaum] Fehler: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============================================================
    // 2. KARTEN
    // ============================================================

    /**
     * Aktualisiert die Hand des Spielers in der View.
     *
     * @param karten Die neue Liste der Karten in der Hand
     */
    public void updateHand(List<Karte> karten) {
        Platform.runLater(() -> {
            handKartenBox.getChildren().clear();
            System.out.println("[SpielRaum] updateHand: " + (karten != null ? karten.size() : 0) + " Karten");

            if (karten != null) {
                for (int i = 0; i < karten.size(); i++) {
                    Karte karte = karten.get(i);
                    final int index = i;
                    String name = karte.getName();
                    String typ = getKartenTypFromName(name);
                    int wert = getKartenWertFromName(name);

                    System.out.println("   Fuege Karte " + i + " hinzu: " + name);

                    Runnable onCardClick = () -> {
                        System.out.println("[SpielRaum] onCardClick fuer: " + name + " (Index: " + index + ")");
                        if (this != null) {
                            onCardSelected(index, name);
                        } else {
                            System.err.println("[SpielRaum] this ist NULL!");
                        }
                    };

                    addCardToHand(name, typ, wert, onCardClick);
                }
                setKartenAnzahl(karten.size());
            }
        });
    }

    /**
     * Fuegt eine einzelne Karte zur Hand hinzu.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp
     * @param wert Der Kartenwert
     * @param onAction Die Aktion, die beim Klick ausgefuehrt wird
     */
    private void addCardToHand(String name, String typ, int wert, Runnable onAction) {
        System.out.println("[SpielRaum] addCardToHand: " + name);
        System.out.println("   onAction = " + (onAction != null ? "nicht null" : "NULL"));

        VBox card = createCardView(name, typ, wert, true);
        card.setCursor(javafx.scene.Cursor.HAND);

        card.setOnMouseClicked(e -> {
            System.out.println("[SpielRaum] KARTE GEKLICKT: " + name);
            System.out.println("   onAction = " + (onAction != null ? "nicht null" : "NULL"));
            if (onAction != null) {
                System.out.println("[SpielRaum] onAction.run() aufgerufen");
                onAction.run();
            } else {
                System.err.println("[SpielRaum] onAction ist NULL!");
            }
        });

        handKartenBox.getChildren().add(card);
        updateKartenAnzahl();
    }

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
        System.out.println("[SpielRaum] onCardSelected: " + kartenName + " (Index: " + kartenIndex + ")");
        System.out.println("   isRevealPhase: " + isRevealPhase);
        System.out.println("   wartetAufServer: " + wartetAufServer);
        System.out.println("   aktuelleHand size: " + (aktuelleHand != null ? aktuelleHand.size() : 0));

        if (isRevealPhase) {
            System.out.println("REVEAL-Phase - Kartenwahl nicht erlaubt!");
            return;
        }

        if (wartetAufServer) {
            System.out.println("Warte bereits auf Server!");
            return;
        }

        if (aktuelleHand == null || kartenIndex >= aktuelleHand.size()) {
            System.err.println("Ungueltiger Kartenindex: " + kartenIndex);
            return;
        }

        gewaehlteKarte = kartenName;
        gewaehlterIndex = kartenIndex;

        Platform.runLater(() -> markCardAsSelected(kartenIndex));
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
        System.out.println("[SpielRaum] sendCardChoice() wurde aufgerufen!");

        if (gewaehlteKarte == null) {
            System.out.println("[SpielRaum] Keine Karte zum Senden!");
            return;
        }

        System.out.println("[SpielRaum] Sende: " + gewaehlteKarte);
        System.out.println("   aktuellerZug: " + aktuellerZug);
        System.out.println("   aktuelleRunde: " + aktuelleRunde);
        System.out.println("   raumName: " + raumName);
        System.out.println("   spieler: " + aktuellerSpieler.benutzername());

        wartetAufServer = true;
        disableCards(true);

        KartenWahlDTO dto = new KartenWahlDTO(
                raumName,
                aktuellerSpieler.benutzername(),
                gewaehlterIndex,
                gewaehlteKarte,
                aktuelleRunde,
                aktuellerZug
        );

        String jsonRequest = Json.toJson(dto);
        System.out.println("[SpielRaum] JSON Request: " + jsonRequest);

        final String karteTemp = gewaehlteKarte;
        final int indexTemp = gewaehlterIndex;

        new Thread(() -> {
            try {
                System.out.println("[SpielRaum] Sende POST-Anfrage...");
                String response = verbindung.post("/spiel/waehleKarte", jsonRequest);
                System.out.println("[SpielRaum] Antwort: " + response);

                Platform.runLater(() -> {
                    if (indexTemp >= 0 && indexTemp < handKartenBox.getChildren().size()) {
                        handKartenBox.getChildren().remove(indexTemp);
                        updateKartenAnzahl();
                        System.out.println("[SpielRaum] Karte entfernt: " + karteTemp);
                    }
                    wartetAufServer = false;
                    disableCards(false);
                    gewaehlteKarte = null;
                    gewaehlterIndex = -1;
                });

            } catch (Exception e) {
                System.err.println("[SpielRaum] Fehler: " + e.getMessage());
                e.printStackTrace();
                Platform.runLater(() -> {
                    wartetAufServer = false;
                    disableCards(false);
                });
            }
        }).start();
    }

    /**
     * Sendet eine Continue-Anfrage an den Server, um das Spiel fortzusetzen.
     * <p>
     * Diese Methode wird nach der REVEAL-Phase aufgerufen, um den naechsten
     * Spielzug einzuleiten.
     * </p>
     */
    private void sendeContinueSpiel() {
        System.out.println("[SpielRaum] Sende continueSpiel...");
        try {
            String jsonRequest = "{\"raumName\":\"" + raumName +
                    "\", \"spielerName\":\"" + aktuellerSpieler.benutzername() + "\"}";
            String response = verbindung.post("/spiel/continue", jsonRequest);
            System.out.println("[SpielRaum] continueSpiel: " + response);
            this.isRevealPhase = false;
        } catch (Exception e) {
            System.err.println("continueSpiel Fehler: " + e.getMessage());
            this.isRevealPhase = false;
        }
    }

    // ============================================================
    // 3. AUSLAGE
    // ============================================================

    /**
     * Fuegt eine Karte zur Auslage hinzu.
     *
     * @param spielerName Der Name des Spielers, der die Karte gespielt hat
     * @param cardName Der Name der Karte
     * @param typ Der Kartentyp
     */
    private void addCardToAuslage(String spielerName, String cardName, String typ) {
        System.out.println("[SpielRaum] addCardToAuslage: " + cardName + " fuer " + spielerName);

        if (auslageBox == null) {
            System.err.println("[SpielRaum] auslageBox ist NULL!");
            return;
        }

        VBox card = createAuslageCard(cardName, typ, spielerName);
        auslageBox.getChildren().add(card);
        System.out.println("[SpielRaum] Auslage hat " + auslageBox.getChildren().size() + " Karten");
    }

    /**
     * Erstellt eine Kartenansicht fuer die Auslage.
     *
     * @param cardName Der Name der Karte
     * @param typ Der Kartentyp
     * @param spielerName Der Name des Spielers
     * @return Die erstellte VBox-Ansicht
     */
    private VBox createAuslageCard(String cardName, String typ, String spielerName) {
        VBox card = new VBox(3);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(4, 6, 4, 6));
        card.setPrefWidth(65);
        card.setPrefHeight(80);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-border-color: #D2691E; -fx-border-width: 2; -fx-border-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0, 0, 2);");

        Image cardImage = loadCardImage(typ);
        if (cardImage != null) {
            ImageView imageView = new ImageView(cardImage);
            imageView.setFitWidth(35);
            imageView.setFitHeight(35);
            imageView.setPreserveRatio(true);
            card.getChildren().add(imageView);
        }

        Label nameLabel = new Label(cardName.length() > 12 ? cardName.substring(0, 10) + "..." : cardName);
        nameLabel.setStyle("-fx-font-size: 7px; -fx-font-weight: bold; -fx-text-fill: #333; -fx-text-alignment: center;");
        card.getChildren().add(nameLabel);

        Label playerLabel = new Label("Spieler: " + (spielerName.length() > 10 ? spielerName.substring(0, 8) + "..." : spielerName));
        playerLabel.setStyle("-fx-font-size: 6px; -fx-text-fill: #666; -fx-font-weight: bold;");
        card.getChildren().add(playerLabel);

        return card;
    }

    // ============================================================
    // 4. UI METHODEN
    // ============================================================

    /**
     * Erstellt eine Kartenansicht fuer die Hand oder Auslage.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp
     * @param wert Der Kartenwert
     * @param isHandCard Ob die Karte in der Hand angezeigt wird
     * @return Die erstellte VBox-Ansicht
     */
    private VBox createCardView(String name, String typ, int wert, boolean isHandCard) {
        VBox card = new VBox(3);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(4));

        String borderColor = getCardBorderColor(typ);

        if (isHandCard) {
            card.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-cursor: hand;");
            card.setPrefWidth(65);
            card.setPrefHeight(90);
            card.setEffect(new DropShadow(3, Color.rgb(0, 0, 0, 0.1)));

            card.setOnMouseEntered(e -> {
                card.setStyle("-fx-background-color: #FFE4B5; -fx-background-radius: 8; -fx-cursor: hand;");
                card.setEffect(new DropShadow(6, Color.rgb(255, 107, 107, 0.2)));
            });
            card.setOnMouseExited(e -> {
                card.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-cursor: hand;");
                card.setEffect(new DropShadow(3, Color.rgb(0, 0, 0, 0.1)));
            });
        }

        Image cardImage = loadCardImage(typ);
        if (cardImage != null) {
            ImageView imageView = new ImageView(cardImage);
            imageView.setFitWidth(isHandCard ? 40 : 30);
            imageView.setFitHeight(isHandCard ? 40 : 30);
            imageView.setPreserveRatio(true);
            card.getChildren().add(imageView);
        }

        Label nameLabel = new Label(name.length() > 15 ? name.substring(0, 13) + "..." : name);
        nameLabel.setStyle("-fx-font-size: " + (isHandCard ? "7px" : "6px") +
                "; -fx-font-weight: bold; -fx-text-fill: #4A4A4A; -fx-text-alignment: center;");
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(isHandCard ? 55 : 45);
        card.getChildren().add(nameLabel);

        if (wert > 0) {
            Label wertLabel = new Label("Wert:" + wert);
            wertLabel.setStyle("-fx-font-size: " + (isHandCard ? "8px" : "6px") +
                    "; -fx-text-fill: #FF6B6B; -fx-font-weight: bold;");
            card.getChildren().add(wertLabel);
        }

        if (isHandCard) {
            card.setStyle(card.getStyle() + " -fx-border-color: " + borderColor + "; -fx-border-width: 2; -fx-border-radius: 8;");
        }

        return card;
    }

    /**
     * Aktualisiert die Anzahl der Karten in der Hand.
     */
    public void updateKartenAnzahl() {
        int count = handKartenBox.getChildren().size();
        kartenAnzahlLabel.setText("(" + count + " Karten)");
    }

    /**
     * Setzt die Anzahl der Karten in der Hand.
     *
     * @param anzahl Die Anzahl der Karten
     */
    public void setKartenAnzahl(int anzahl) {
        kartenAnzahlLabel.setText("(" + anzahl + " Karten)");
    }

    /**
     * Aktiviert oder deaktiviert die Karten in der Hand.
     *
     * @param disabled true, wenn die Karten deaktiviert werden sollen
     */
    public void disableCards(boolean disabled) {
        handKartenBox.setDisable(disabled);
        for (Node card : handKartenBox.getChildren()) {
            card.setOpacity(disabled ? 0.6 : 1.0);
            card.setMouseTransparent(disabled);
        }
    }

    /**
     * Markiert eine Karte in der Hand als ausgewaehlt.
     *
     * @param index Der Index der ausgewaehlten Karte
     */
    public void markCardAsSelected(int index) {
        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            Node selected = handKartenBox.getChildren().get(index);
            if (selected instanceof VBox) {
                VBox card = (VBox) selected;
                card.setStyle(card.getStyle() + " -fx-border-color: #FF6B6B; -fx-border-width: 3;");
                card.setEffect(new Glow(0.3));
            }
        }
    }

    /**
     * Aktualisiert die Anzeige der Gegner.
     */
    private void updateGegner() {
        if (gegnerBox == null) return;
        Platform.runLater(() -> {
            gegnerBox.getChildren().clear();
        });
    }

    /**
     * Aktualisiert die Rundenanzeige.
     *
     * @param runde Die aktuelle Runde
     */
    public void updateRunde(int runde) {
        if (rundeLabel == null) return;
        rundeLabel.setText("Runde " + runde);
        System.out.println("[SpielRaum] Runde: " + runde);
    }

    /**
     * Aktualisiert die Timer-Anzeige.
     *
     * @param sekunden Die verbleibenden Sekunden
     */
    public void updateTimer(int sekunden) {
        timerLabel.setText(sekunden + "s");
        if (timerProgress != null) {
            double progress = (double) sekunden / 30;
            timerProgress.setProgress(Math.max(0, Math.min(1, progress)));
        }
    }

    /**
     * Setzt den Timer zurueck auf 30 Sekunden.
     */
    public void resetTimer() {
        updateTimer(30);
    }

    /**
     * Startet den Timer mit der angegebenen Anzahl Sekunden.
     *
     * @param seconds Die Anzahl Sekunden
     */
    private void startTimer(int seconds) {
        remainingSeconds = seconds;
        timerLabel.setText(remainingSeconds + "s");
        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            remainingSeconds--;
            timerLabel.setText(remainingSeconds + "s");
            if (remainingSeconds <= 0) {
                timer.stop();
                onTimerFinished();
            }
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
        System.out.println("[SpielRaum] Timer gestartet: " + seconds + "s");
    }

    /**
     * Wird aufgerufen, wenn der Timer abgelaufen ist.
     */
    private void onTimerFinished() {
        System.out.println("[SpielRaum] Timer abgelaufen!");
    }

    // ============================================================
    // 5. CHAT
    // ============================================================

    /**
     * Behandelt das Verlassen des Spielraums.
     *
     * @param actionEvent Das ausloesende Event
     */
    @FXML
    public void handleClickQuit(ActionEvent actionEvent) {
        System.out.println("[SpielRaum] Verlasse Spielraum " + raumName);
        
        // Polling threads stoppen
        stop();
        
        // Server benachrichtigen (optional, aber empfohlen)
        new Thread(() -> {
            try {
                String leaveDTO = String.format("{\"raumName\":\"%s\", \"benutzername\":\"%s\"}", raumName, session.getBenutzername());
                verbindung.post("/rooms/leave", leaveDTO);
            } catch (Exception e) {
                System.err.println("[SpielRaum] Fehler beim Abmelden vom Server: " + e.getMessage());
            }
        }).start();

        // Zurueck zur Lobby
        Platform.runLater(() -> {
            try {
                Stage stage = (Stage) quit.getScene().getWindow();
                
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
                System.out.println("[SpielRaum] Zurueck zur Lobby navigiert.");
            } catch (Exception e) {
                e.printStackTrace();
                // Fallback: Wenn Lobby-Laden fehlschlaegt, zumindest das Fenster schliessen
                Stage stage = (Stage) quit.getScene().getWindow();
                stage.close();
            }
        });
    }

    /**
     * Meldet den aktuellen Spieler ab und kehrt zum Login-Bildschirm zurück.
     *
     * @param actionEvent Das ausloesende Event
     */
    @FXML
    public void handleLogout(ActionEvent actionEvent) {
        System.out.println("[SpielRaum] Abmelden...");
        
        stop();
        
        // Server benachrichtigen
        if (verbindung != null && session != null) {
            new Thread(() -> {
                try {
                    String logoutJson = String.format("{\"benutzername\":\"%s\"}", session.getBenutzername());
                    verbindung.post("/auth/logout", logoutJson);
                } catch (Exception e) {
                    System.err.println("[SpielRaum] Fehler beim Logout-Request: " + e.getMessage());
                }
            }).start();
        }

        Platform.runLater(() -> {
            try {
                Stage stage = (Stage) logoutButton.getScene().getWindow();
                org.sushi.client.gui.VorraumView vorraumView = new org.sushi.client.gui.VorraumView(stage);
                new VorraumController(vorraumView, verbindung, null, new org.sushi.client.event.ClientEventBus());
                vorraumView.show();
                System.out.println("[SpielRaum] Zurueck zum Login navigiert.");
            } catch (Exception e) {
                e.printStackTrace();
                Stage stage = (Stage) logoutButton.getScene().getWindow();
                stage.close();
            }
        });
    }

    /**
     * Behandelt das Senden einer Chat-Nachricht.
     *
     * @param actionEvent Das ausloesende Event
     */
    @FXML
    public void handleClickSend(ActionEvent actionEvent) {
        String text = messageField.getText().trim();
        if (text.isEmpty()) return;

        addMessageRight(text);
        Message msg = new Message(session.getBenutzername(), text, LocalDateTime.now(), roomId);
        chatClientService.sendMessage(msg);
        messageField.clear();
    }

    /**
     * Fuegt eine Chat-Nachricht von einem anderen Spieler hinzu.
     *
     * @param text Der Nachrichtentext
     */
    public void addMessageLeft(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-background-color: #dfefff; -fx-padding: 8; -fx-background-radius: 10; -fx-text-fill: #2d3436; -fx-wrap-text: true;");
        HBox box = new HBox(label);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setMaxWidth(300);
        messagesBox.getChildren().add(box);
        scrollToBottom();
    }

    /**
     * Fuegt eine eigene Chat-Nachricht hinzu.
     *
     * @param text Der Nachrichtentext
     */
    public void addMessageRight(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-background-color: #74b9ff; -fx-padding: 8; -fx-background-radius: 10; -fx-text-fill: white; -fx-wrap-text: true;");
        HBox box = new HBox(label);
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setMaxWidth(300);
        messagesBox.getChildren().add(box);
        scrollToBottom();
    }

    /**
     * Scrollt die Chat-Ansicht nach unten.
     */
    private void scrollToBottom() {
        scrollPane.layout();
        Platform.runLater(() -> scrollPane.setVvalue(1.0));
    }

    /**
     * Startet das Polling fuer Chat-Nachrichten.
     */
    private void startChatPolling() {
        chatPollingThread = new Thread(() -> {
            while (running && !Thread.currentThread().isInterrupted()) {
                try {
                    Platform.runLater(() -> {
                        if (chatClientService != null) {
                            chatClientService.fetchLastMessage();
                        }
                    });
                    Thread.sleep(500);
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

    // ============================================================
    // 6. TEST - BOUTON POUR ENVOYER UNE CARTE
    // ============================================================

    /**
     * Testmethode zum Senden einer Karte (fuer Entwicklungszwecke).
     */
    @FXML
    public void testSendCard() {
        System.out.println("[SpielRaum] TEST BUTTON GEKLICKT!");
        System.out.println("   raumName: " + raumName);
        System.out.println("   spieler: " + (aktuellerSpieler != null ? aktuellerSpieler.benutzername() : "NULL"));
        System.out.println("   verbindung: " + (verbindung != null ? "nicht null" : "NULL"));

        if (verbindung == null) {
            System.err.println("[SpielRaum] verbindung ist NULL!");
            return;
        }

        try {
            String json = "{\"raumName\":\"" + raumName + "\",\"spielerName\":\"" +
                    aktuellerSpieler.benutzername() + "\",\"kartenIndex\":0,\"kartenName\":\"Wasabi\",\"runde\":1,\"zug\":1}";

            System.out.println("[SpielRaum] Sende Test: " + json);
            String response = verbindung.post("/spiel/waehleKarte", json);
            System.out.println("[SpielRaum] Testantwort: " + response);

        } catch (Exception e) {
            System.err.println("[SpielRaum] Testfehler: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============================================================
    // 7. HILFSMETHODEN
    // ============================================================

    /**
     * Bestimmt den Kartentyp anhand des Kartennamens.
     *
     * @param kartenName Der Name der Karte
     * @return Der Kartentyp als String
     */
    private String getKartenTypFromName(String kartenName) {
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
     * Bestimmt den Kartenwert anhand des Kartennamens.
     *
     * @param kartenName Der Name der Karte
     * @return Der Kartenwert als Integer
     */
    private int getKartenWertFromName(String kartenName) {
        String name = kartenName.toLowerCase();
        if (name.contains("lachs")) return 2;
        if (name.contains("thunfisch")) return 3;
        if (name.contains("ei")) return 1;
        return 0;
    }

    /**
     * Konvertiert eine Liste von Kartennamen in eine Liste von Karte-Objekten.
     *
     * @param kartenNamen Die Liste der Kartennamen
     * @return Die Liste der Karte-Objekte
     */
    private List<Karte> convertStringToKarten(List<String> kartenNamen) {
        List<Karte> karten = new ArrayList<>();
        if (kartenNamen == null) return karten;
        for (String name : kartenNamen) {
            String typ = getKartenTypFromName(name);
            karten.add(new DummyKarte(name, typ));
        }
        return karten;
    }

    /**
     * Bestimmt die Randfarbe fuer eine Karte basierend auf ihrem Typ.
     *
     * @param typ Der Kartentyp
     * @return Der Hex-Farbcode als String
     */
    private String getCardBorderColor(String typ) {
        switch (typ.toLowerCase()) {
            case "maki": return "#2ECC71";
            case "tempura": return "#E67E22";
            case "sashimi": return "#E74C3C";
            case "nigiri": return "#F1C40F";
            case "wasabi": return "#1ABC9C";
            case "pudding": return "#9B59B6";
            case "staebchen": return "#3498DB";
            case "teigtasche": return "#E67E22";
            default: return "#D2691E";
        }
    }

    /**
     * Laedt ein Kartenbild aus dem Cache oder von der Festplatte.
     *
     * @param typ Der Kartentyp
     * @return Das geladene Image oder null
     */
    private Image loadCardImage(String typ) {
        String path = "/images/Karten/" + typ.toLowerCase() + ".png";
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }
        try {
            var url = getClass().getResourceAsStream(path);
            if (url == null) return null;
            Image image = new Image(url, 80, 100, true, true);
            imageCache.put(path, image);
            return image;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Zeigt eine Informationsmeldung an.
     *
     * @param message Die anzuzeigende Nachricht
     */
    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ============================================================
    // 8. STOP
    // ============================================================

    /**
     * Stoppt den SpielRaumController.
     * <p>
     * Beendet alle Polling-Threads und den Timer.
     * </p>
     */
    public void stop() {
        System.out.println("[SpielRaum] stop() aufgerufen");
        running = false;
        if (pollingThread != null) {
            pollingThread.interrupt();
        }
        if (chatPollingThread != null) {
            chatPollingThread.interrupt();
        }
        if (timer != null) {
            timer.stop();
        }
        System.out.println("[SpielRaum] SpielRaumController gestoppt");
    }
}