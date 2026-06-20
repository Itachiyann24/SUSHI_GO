package org.sushi.client.gui;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.sushi.client.controller.SpielController;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielerDTO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Die View-Klasse für das Spiel (Spielansicht).
 * Mit Animations- und UI-Verbesserungen.
 * Zeigt die Handkarten, Gegner, Auslage, Timer und Chat.
 *
 * @author SEP Gruppe 06
 * @version 4.0
 */
public class SpielView {

    /** Das Hauptfenster der Anwendung */
    private final Stage stage;

    /** Der Controller für die Spiel-Logik */
    private final SpielController controller;

    // ========== HEADER-ELEMENTE ==========

    /** Label für die aktuelle Runde */
    private Label rundeLabel;

    /** Label für die Punkteanzeige */
    private Label punkteLabel;

    /** Label für den Timer */
    private Label timerLabel;

    /** Container für den Timer (für Farbwechsel) */
    private HBox timerBox;

    /** Fortschrittsanzeige für den Timer (animiert) */
    private ProgressIndicator timerProgress;

    // ========== SPIEL-ELEMENTE ==========

    /** Container für die Handkarten des Spielers */
    private HBox handKartenBox;

    /** Container für die Gegner-Anzeige */
    private HBox gegnerBox;

    /** Container für die ausgespielten Karten */
    private HBox auslageBox;

    /** Label für die Anzahl der Karten in der Hand */
    private Label kartenAnzahlLabel;

    /** Label für den Titel der Hand */
    private Label handTitleLabel;

    // ========== CHAT-ELEMENTE ==========

    /** Container für Chat-Nachrichten */
    private VBox chatMessagesBox;

    /** ScrollPane für den Chat */
    private ScrollPane chatScrollPane;

    /** Eingabefeld für Chat-Nachrichten */
    private TextField chatInputField;

    // ========== TIMER ==========

    /** Timeline für den Timer */
    private Timeline timerTimeline;

    /** Aktuelle Sekunden des Timers */
    private int timerSeconds = 30;

    /** Maximale Sekunden des Timers */
    private static final int MAX_TIMER = 30;

    // ========== CACHES ==========

    /** Cache für Kartenbilder (Performance-Optimierung) */
    private static final Map<String, Image> imageCache = new HashMap<>();

    /** Cache für Icons (Performance-Optimierung) */
    private static final Map<String, Image> iconCache = new HashMap<>();

    /** Tooltip-Texte für die Karten */
    private static final Map<String, String> cardTooltips = new HashMap<>();

    // Statischer Initialisierungsblock für Tooltips
    static {
        cardTooltips.put("maki", "Maki: 6 Punkte für die meisten Rollen, 3 für die zweitmeisten");
        cardTooltips.put("tempura", "Tempura: 5 Punkte für jedes Paar");
        cardTooltips.put("sashimi", "Sashimi: 10 Punkte für jedes Trio");
        cardTooltips.put("nigiri", "Nigiri: 1-3 Punkte je nach Sorte (Lachs=2, Thunfisch=3, Ei=1)");
        cardTooltips.put("wasabi", "Wasabi: Verdreifacht den nächsten Nigiri");
        cardTooltips.put("pudding", "Pudding: Bonus am Spielende (+6/-6)");
        cardTooltips.put("staebchen", "Stäbchen: Erlaubt 2 Karten in einem Zug zu spielen");
        cardTooltips.put("teigtasche", "Teigtasche: 1,3,6,10,15 Punkte progressiv");
    }

    /**
     * Konstruktor für die SpielView.
     *
     * @param stage Das Hauptfenster der Anwendung
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param session Die Client-Session
     * @param spieler Der aktuelle Spieler
     * @param raumName Der Name des Spielraums
     */
    public SpielView(Stage stage, ClientVerbindung verbindung,
                     ClientSession session, SpielerDTO spieler, String raumName) {
        this.stage = stage;
        this.controller = new SpielController();
        this.controller.init(verbindung, session, spieler, raumName);
        this.controller.setView(this);
        initUI();

        // Fenster maximieren für bessere Darstellung
        stage.setMaximized(true);

        // Testkarten anzeigen (für Entwicklung)
        Platform.runLater(() -> {
            addTestCards();
            startTimer();
        });
    }

    /**
     * Initialisiert die komplette Benutzeroberfläche.
     */
    private void initUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #FFF8E7;");

        // Kopfbereich (Header)
        HBox header = createHeader();
        mainLayout.setTop(header);

        // Mittelbereich (Center)
        VBox centerBox = createCenterBox();
        mainLayout.setCenter(centerBox);

        // Rechter Bereich (Chat)
        VBox rightPanel = createChatPanel();
        rightPanel.setPrefWidth(220);
        mainLayout.setRight(rightPanel);

        // Szene erstellen
        Scene scene = new Scene(mainLayout, 1100, 750);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Spiel");
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
    }

    // ========== HEADER ==========

    /**
     * Erstellt den Kopfbereich (Header) der Spielansicht.
     *
     * @return Die zusammengebaute HBox für den Header
     */
    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 20, 12, 20));
        header.setStyle("-fx-background-color: #FFEFE6; -fx-border-color: #FF6B6B; -fx-border-width: 3 0 3 0;");

        // Zurück-Button mit Icon
        Button backBtn = createIconButton("/images/Icons/back.png", 28, 28);
        backBtn.setOnAction(e -> controller.onLeaveGame());

        // Titel mit Sushi-Icon
        ImageView sushiIcon = loadIcon("/images/Icons/sushi.png", 28, 28);
        Label titleLabel = new Label("SUSHI GO!");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");

        HBox titleBox = new HBox(8);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        if (sushiIcon != null) titleBox.getChildren().add(sushiIcon);
        titleBox.getChildren().add(titleLabel);

        // Platzhalter für flexible Anordnung
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Timer mit Fortschrittsanzeige
        HBox timerContainer = new HBox(8);
        timerContainer.setAlignment(Pos.CENTER);

        timerProgress = new ProgressIndicator(1.0);
        timerProgress.setPrefSize(40, 40);
        timerProgress.setStyle("-fx-progress-color: #2ECC71;");

        timerBox = new HBox(6);
        timerBox.setAlignment(Pos.CENTER);
        timerBox.setStyle("-fx-background-color: #FFE066; -fx-background-radius: 20; -fx-padding: 4 12;");

        timerLabel = new Label("30s");
        timerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;");
        timerBox.getChildren().add(timerLabel);

        timerContainer.getChildren().addAll(timerProgress, timerBox);

        // Runden-Anzeige
        rundeLabel = new Label("Runde 1");
        rundeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #D2691E; -fx-background-color: white; -fx-padding: 4 14; -fx-background-radius: 20;");

        // Punkte-Anzeige
        punkteLabel = new Label("🏆 0");
        punkteLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B; -fx-background-color: white; -fx-padding: 4 14; -fx-background-radius: 20;");

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        // Verlassen-Button mit Icon
        Button leaveBtn = createIconButton("/images/Icons/quit.png", 24, 24);
        leaveBtn.setOnAction(e -> controller.onLeaveGame());

        header.getChildren().addAll(backBtn, titleBox, spacer, timerContainer, rundeLabel, punkteLabel, spacer2, leaveBtn);
        return header;
    }

    /**
     * Erstellt einen Button mit Icon.
     *
     * @param path Der Pfad zum Icon
     * @param width Die Breite des Icons
     * @param height Die Höhe des Icons
     * @return Der konfigurierte Button
     */
    private Button createIconButton(String path, int width, int height) {
        Button btn = new Button();
        btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 5;");

        ImageView icon = loadIcon(path, width, height);
        if (icon != null) {
            btn.setGraphic(icon);
        } else {
            // Fallback: Text wenn Icon nicht gefunden
            btn.setText("←");
            btn.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #D2691E; -fx-background-color: transparent; -fx-cursor: hand;");
        }
        return btn;
    }

    // ========== CENTER ==========

    /**
     * Erstellt den Mittelbereich mit Gegnern, Auslage und Handkarten.
     *
     * @return Die zusammengebaute VBox für den Mittelbereich
     */
    private VBox createCenterBox() {
        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.TOP_CENTER);
        centerBox.setPadding(new Insets(15, 20, 20, 20));
        centerBox.setVgrow(centerBox, Priority.ALWAYS);

        // ===== Gegner-Bereich (oben) =====
        gegnerBox = new HBox(15);
        gegnerBox.setAlignment(Pos.CENTER);
        gegnerBox.setStyle("-fx-padding: 8; -fx-background-color: rgba(255,244,235,0.5); -fx-background-radius: 12; -fx-border-color: #FFE4B5; -fx-border-radius: 12;");
        gegnerBox.setMinHeight(80);
        gegnerBox.setMaxHeight(150);

        // Standard-Anzeige wenn keine Gegner
        Label noGegner = new Label("👥 Gegner werden hier angezeigt");
        noGegner.setStyle("-fx-text-fill: #999; -fx-font-size: 13px;");
        gegnerBox.getChildren().add(noGegner);

        // ===== Auslage-Bereich (Mitte) =====
        VBox auslageContainer = new VBox(8);
        auslageContainer.setAlignment(Pos.CENTER);
        auslageContainer.setStyle("-fx-padding: 12; -fx-background-color: rgba(255,244,235,0.5); -fx-background-radius: 12; -fx-border-color: #FFE4B5; -fx-border-radius: 12;");

        Label auslageTitle = new Label("🃏 Ausgespielte Karten");
        auslageTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 13px; -fx-font-weight: bold;");

        auslageBox = new HBox(8);
        auslageBox.setAlignment(Pos.CENTER);
        auslageBox.setMinHeight(50);
        auslageContainer.getChildren().addAll(auslageTitle, auslageBox);

        // ===== Hand-Bereich (unten) =====
        VBox handContainer = new VBox(8);
        handContainer.setAlignment(Pos.CENTER);
        handContainer.setStyle("-fx-padding: 12; -fx-background-color: rgba(255,244,235,0.5); -fx-background-radius: 12; -fx-border-color: #FFE4B5; -fx-border-radius: 12;");
        VBox.setVgrow(handContainer, Priority.ALWAYS);

        HBox handHeader = new HBox(10);
        handHeader.setAlignment(Pos.CENTER_LEFT);

        handTitleLabel = new Label("🎴 Deine Hand");
        handTitleLabel.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 14px; -fx-font-weight: bold;");

        kartenAnzahlLabel = new Label("(0 Karten)");
        kartenAnzahlLabel.setStyle("-fx-text-fill: #999; -fx-font-size: 12px;");

        handHeader.getChildren().addAll(handTitleLabel, kartenAnzahlLabel);

        handKartenBox = new HBox(8);
        handKartenBox.setAlignment(Pos.CENTER);
        handKartenBox.setMinHeight(160);
        handKartenBox.setStyle("-fx-background-color: rgba(255,255,255,0.3); -fx-background-radius: 10; -fx-padding: 10;");

        handContainer.getChildren().addAll(handHeader, handKartenBox);

        centerBox.getChildren().addAll(gegnerBox, auslageContainer, handContainer);
        return centerBox;
    }

    // ========== CHAT ==========

    /**
     * Erstellt den Chat-Bereich auf der rechten Seite.
     *
     * @return Die zusammengebaute VBox für den Chat
     */
    private VBox createChatPanel() {
        VBox chatPanel = new VBox(8);
        chatPanel.setPadding(new Insets(10));
        chatPanel.setStyle("-fx-background-color: linear-gradient(to bottom, #FFEFE6, #FFE4D0); -fx-border-color: #FF6B6B; -fx-border-width: 0 0 0 2;");

        // Chat-Titel
        Label chatTitle = new Label("💬 Chat");
        chatTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 14px; -fx-font-weight: bold;");

        // Chat-Nachrichten Container
        chatMessagesBox = new VBox(4);
        chatMessagesBox.setPadding(new Insets(8));
        chatMessagesBox.setStyle("-fx-background-color: rgba(255,255,255,0.7); -fx-background-radius: 8;");

        // Scrollbarer Chat
        chatScrollPane = new ScrollPane(chatMessagesBox);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setPrefHeight(350);
        chatScrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);

        // Eingabe-Bereich
        HBox inputBox = new HBox(5);
        chatInputField = new TextField();
        chatInputField.setPromptText("Nachricht...");
        chatInputField.setStyle("-fx-background-radius: 15; -fx-padding: 6; -fx-background-color: white; -fx-border-color: #FFE4B5; -fx-border-radius: 15;");
        HBox.setHgrow(chatInputField, Priority.ALWAYS);
        chatInputField.setOnAction(e -> controller.onSendMessage(chatInputField.getText()));

        Button sendBtn = createIconButton("/images/Icons/send.png", 20, 20);
        sendBtn.setStyle("-fx-background-color: #4ECDC4; -fx-background-radius: 15; -fx-cursor: hand; -fx-padding: 6 10;");
        sendBtn.setOnAction(e -> controller.onSendMessage(chatInputField.getText()));

        inputBox.getChildren().addAll(chatInputField, sendBtn);

        chatPanel.getChildren().addAll(chatTitle, chatScrollPane, inputBox);
        return chatPanel;
    }

    // ========== ICONS & BILDER ==========

    /**
     * Lädt ein Icon aus dem resources-Ordner.
     *
     * @param path Der Pfad zum Icon
     * @param width Die gewünschte Breite
     * @param height Die gewünschte Höhe
     * @return ImageView oder null bei Fehler
     */
    private ImageView loadIcon(String path, int width, int height) {
        try {
            // Cache prüfen
            if (iconCache.containsKey(path)) {
                Image image = iconCache.get(path);
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(width);
                imageView.setFitHeight(height);
                imageView.setPreserveRatio(true);
                return imageView;
            }

            var url = getClass().getResourceAsStream(path);
            if (url == null) return null;

            Image image = new Image(url);
            iconCache.put(path, image);

            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(width);
            imageView.setFitHeight(height);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception e) {
            System.err.println("Fehler beim Laden von " + path + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Lädt ein Kartenbild aus den Ressourcen.
     *
     * @param typ Der Kartentyp (z.B. "maki", "tempura")
     * @return Das geladene Image oder null bei Fehler
     */
    private Image loadCardImage(String typ) {
        String path = "/images/Karten/" + typ.toLowerCase() + ".png";

        // Cache prüfen
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        try {
            var url = getClass().getResourceAsStream(path);
            if (url == null) {
                // Alternative: mit Großbuchstabe
                String altPath = "/images/Karten/" + typ.substring(0, 1).toUpperCase() + typ.substring(1) + ".png";
                url = getClass().getResourceAsStream(altPath);
                if (url == null) return null;
                path = altPath;
            }
            Image image = new Image(url, 80, 100, true, true);
            imageCache.put(path, image);
            return image;
        } catch (Exception e) {
            return null;
        }
    }

    // ========== KARTEN ==========

    /**
     * Erstellt eine visuelle Kartenansicht mit professionellem Design.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp (für die Farbe und das Bild)
     * @param wert Der Punktwert der Karte
     * @param isHandCard true für Handkarte, false für Auslagekarte
     * @return Die erstellte Karten-View
     */
    private VBox createCardView(String name, String typ, int wert, boolean isHandCard) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(6));

        String borderColor = getCardBorderColor(typ);
        DropShadow shadow = new DropShadow();
        shadow.setRadius(6);
        shadow.setOffsetY(3);
        shadow.setColor(Color.rgb(0, 0, 0, 0.15));

        if (isHandCard) {
            // Stil für Handkarten
            card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-cursor: hand;");
            card.setEffect(shadow);
            card.setPrefWidth(95);
            card.setPrefHeight(135);

            // Tooltip mit Karteninfo
            Tooltip tooltip = new Tooltip(cardTooltips.getOrDefault(typ.toLowerCase(), "Karte: " + name));
            tooltip.setStyle("-fx-font-size: 11px; -fx-background-color: #333; -fx-text-fill: white; -fx-background-radius: 5;");
            Tooltip.install(card, tooltip);

            // Hover-Effekt (Float)
            card.setOnMouseEntered(e -> {
                card.setTranslateY(-10);
                card.setScaleX(1.05);
                card.setScaleY(1.05);
                card.setStyle("-fx-background-color: #FFE4B5; -fx-background-radius: 10; -fx-cursor: hand;");
                card.setEffect(new DropShadow(15, Color.rgb(255, 107, 107, 0.4)));
            });
            card.setOnMouseExited(e -> {
                card.setTranslateY(0);
                card.setScaleX(1.0);
                card.setScaleY(1.0);
                card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-cursor: hand;");
                card.setEffect(shadow);
            });

            // Flip-Animation bei Klick
            card.setOnMouseClicked(e -> {
                RotateTransition rotate = new RotateTransition(Duration.millis(300), card);
                rotate.setByAngle(360);
                rotate.setCycleCount(1);
                rotate.play();
            });

        } else {
            // Stil für Auslagekarten
            card.setStyle("-fx-background-color: #FFE4B5; -fx-background-radius: 8;");
            card.setPrefWidth(75);
            card.setPrefHeight(100);
        }

        // Kartenbild
        Image cardImage = loadCardImage(typ);
        if (cardImage != null) {
            ImageView imageView = new ImageView(cardImage);
            imageView.setFitWidth(isHandCard ? 65 : 50);
            imageView.setFitHeight(isHandCard ? 65 : 50);
            imageView.setPreserveRatio(true);
            card.getChildren().add(imageView);
        }

        // Kartenname
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: " + (isHandCard ? "10px" : "9px") +
                "; -fx-font-weight: bold; -fx-text-fill: #4A4A4A;");
        card.getChildren().add(nameLabel);

        // Punktwert (nur anzeigen wenn > 0)
        if (wert > 0) {
            Label wertLabel = new Label("⭐" + wert);
            wertLabel.setStyle("-fx-font-size: " + (isHandCard ? "10px" : "8px") +
                    "; -fx-text-fill: #FF6B6B; -fx-font-weight: bold;");
            card.getChildren().add(wertLabel);
        }

        // Farbige Bordure
        card.setStyle(card.getStyle() + " -fx-border-color: " + borderColor + "; -fx-border-width: 2.5; -fx-border-radius: 10;");

        return card;
    }

    /**
     * Gibt die Border-Farbe basierend auf dem Kartentyp zurück.
     *
     * @param typ Der Kartentyp
     * @return Die Hex-Farbe als String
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

    // ========== TIMER ==========

    /**
     * Startet den Timer mit 30 Sekunden.
     * Der Timer aktualisiert sich jede Sekunde.
     */
    private void startTimer() {
        timerSeconds = MAX_TIMER;
        updateTimer(timerSeconds);

        if (timerTimeline != null) {
            timerTimeline.stop();
        }

        timerTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timerSeconds--;
            updateTimer(timerSeconds);

            // Farbwechsel bei < 5 Sekunden (Rot)
            if (timerSeconds <= 5) {
                timerProgress.setStyle("-fx-progress-color: #E74C3C;");
                timerBox.setStyle("-fx-background-color: #FF6B6B; -fx-background-radius: 20; -fx-padding: 4 12;");
                timerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
            } else if (timerSeconds <= 10) {
                // Orange bei < 10 Sekunden
                timerProgress.setStyle("-fx-progress-color: #F39C12;");
            }

            if (timerSeconds <= 0) {
                timerTimeline.stop();
                // TODO: Automatische Kartenauswahl
            }
        }));
        timerTimeline.setCycleCount(Timeline.INDEFINITE);
        timerTimeline.play();
    }

    /**
     * Setzt den Timer zurück und startet neu.
     */
    public void resetTimer() {
        if (timerTimeline != null) {
            timerTimeline.stop();
        }
        startTimer();
    }

    // ========== GEGNER ==========

    /**
     * Lädt einen Avatar aus den Ressourcen.
     *
     * @param avatarPath Der Pfad zum Avatar
     * @return ImageView oder null
     */
    private ImageView loadAvatar(String avatarPath) {
        if (avatarPath == null || avatarPath.isEmpty()) {
            return null;
        }

        try {
            if (iconCache.containsKey(avatarPath)) {
                Image image = iconCache.get(avatarPath);
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(40);
                imageView.setFitHeight(40);
                imageView.setPreserveRatio(true);
                return imageView;
            }

            var url = getClass().getResourceAsStream(avatarPath);
            if (url == null) return null;

            Image image = new Image(url);
            iconCache.put(avatarPath, image);

            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(40);
            imageView.setFitHeight(40);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception e) {
            System.err.println("Fehler beim Laden des Avatars: " + e.getMessage());
            return null;
        }
    }

    /**
     * Setzt die Anzeige der Gegner mit Avataren und Kartencount.
     *
     * @param gegnerList Liste der Gegner (SpielerDTO)
     * @param kartenProSpieler Anzahl der Karten pro Spieler
     */
    public void setGegner(List<SpielerDTO> gegnerList, int kartenProSpieler) {
        gegnerBox.getChildren().clear();

        if (gegnerList == null || gegnerList.isEmpty()) {
            Label noGegner = new Label("👥 Keine Gegner");
            noGegner.setStyle("-fx-text-fill: #999; -fx-font-size: 13px;");
            gegnerBox.getChildren().add(noGegner);
            return;
        }

        for (SpielerDTO spieler : gegnerList) {
            VBox gegnerCard = new VBox(5);
            gegnerCard.setAlignment(Pos.CENTER);
            gegnerCard.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 8 12; -fx-border-color: #D2691E; -fx-border-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 4, 0.1, 0, 2);");
            gegnerCard.setMinWidth(80);
            gegnerCard.setMaxWidth(100);

            // Avatar
            ImageView avatar = loadAvatar(spieler.avatarPath());
            if (avatar != null) {
                avatar.setFitWidth(45);
                avatar.setFitHeight(45);
                avatar.setPreserveRatio(true);
                gegnerCard.getChildren().add(avatar);
            } else {
                // Fallback: Emoji
                Label defaultAvatar = new Label("👤");
                defaultAvatar.setStyle("-fx-font-size: 30px;");
                gegnerCard.getChildren().add(defaultAvatar);
            }

            // Name
            Label nameLabel = new Label(spieler.benutzername());
            nameLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #4A4A4A; -fx-text-alignment: center;");
            nameLabel.setWrapText(true);
            gegnerCard.getChildren().add(nameLabel);

            // Kartenanzahl
            Label cardCount = new Label("🎴 " + kartenProSpieler);
            cardCount.setStyle("-fx-font-size: 11px; -fx-text-fill: #999;");
            gegnerCard.getChildren().add(cardCount);

            // Status
            Label statusLabel = new Label("🟢 wartet");
            statusLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #2ECC71;");
            gegnerCard.getChildren().add(statusLabel);

            gegnerBox.getChildren().add(gegnerCard);
        }
    }

    // ========== ÖFFENTLICHE METHODEN ==========

    /**
     * Fügt eine Karte zur Hand des Spielers hinzu.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp (für die Farbe und das Bild)
     * @param wert Der Punktwert der Karte
     * @param onAction Die Aktion beim Klick auf die Karte
     */
    public void addCardToHand(String name, String typ, int wert, Runnable onAction) {
        VBox card = createCardView(name, typ, wert, true);
        card.setOnMouseClicked(e -> {
            if (onAction != null) onAction.run();
        });
        handKartenBox.getChildren().add(card);
        updateKartenAnzahl();

        // Animation beim Hinzufügen (Einblenden + Skalieren)
        FadeTransition fade = new FadeTransition(Duration.millis(300), card);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        ScaleTransition scale = new ScaleTransition(Duration.millis(300), card);
        scale.setFromX(0.5);
        scale.setFromY(0.5);
        scale.setToX(1);
        scale.setToY(1);
        scale.play();
    }

    /**
     * Fügt eine Karte zur Auslage hinzu.
     *
     * @param spielerName Der Name des Spielers, der die Karte gespielt hat
     * @param cardName Der Name der Karte
     * @param typ Der Kartentyp
     */
    public void addCardToAuslage(String spielerName, String cardName, String typ) {
        VBox card = createCardView(cardName, typ, 0, false);
        Label spielerLabel = new Label(spielerName);
        spielerLabel.setStyle("-fx-font-size: 8px; -fx-text-fill: #666;");
        card.getChildren().add(0, spielerLabel);
        auslageBox.getChildren().add(card);

        // Animation beim Hinzufügen (Einblenden)
        FadeTransition fade = new FadeTransition(Duration.millis(400), card);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    /**
     * Aktualisiert die Anzahl der Karten in der Hand.
     */
    public void updateKartenAnzahl() {
        int count = handKartenBox.getChildren().size();
        kartenAnzahlLabel.setText("(" + count + " Karten)");
    }

    /**
     * Fügt Testkarten zur Hand hinzu (für Entwicklung und Test).
     */
    public void addTestCards() {
        addCardToHand("Maki (1)", "maki", 0, () -> System.out.println("Maki gewählt"));
        addCardToHand("Maki (2)", "maki", 0, () -> System.out.println("Maki gewählt"));
        addCardToHand("Tempura", "tempura", 0, () -> System.out.println("Tempura gewählt"));
        addCardToHand("Sashimi", "sashimi", 0, () -> System.out.println("Sashimi gewählt"));
        addCardToHand("Wasabi", "wasabi", 0, () -> System.out.println("Wasabi gewählt"));
        addCardToHand("Nigiri (Lachs)", "nigiri", 2, () -> System.out.println("Lachs gewählt"));
        addCardToHand("Nigiri (Thunfisch)", "nigiri", 3, () -> System.out.println("Thunfisch gewählt"));
        addCardToHand("Nigiri (Ei)", "nigiri", 1, () -> System.out.println("Ei gewählt"));
        addCardToHand("Pudding", "pudding", 0, () -> System.out.println("Pudding gewählt"));
        addCardToHand("Stäbchen", "staebchen", 0, () -> System.out.println("Stäbchen gewählt"));
        addCardToHand("Teigtasche", "teigtasche", 0, () -> System.out.println("Teigtasche gewählt"));
    }

    /**
     * Leert die Hand des Spielers.
     */
    public void clearHand() {
        handKartenBox.getChildren().clear();
        updateKartenAnzahl();
    }

    /**
     * Leert die Auslage.
     */
    public void clearAuslage() {
        auslageBox.getChildren().clear();
    }

    /**
     * Markiert eine Karte als ausgewählt (visuell hervorheben).
     *
     * @param index Der Index der Karte in der Hand
     */
    public void markCardAsSelected(int index) {
        // Vorherige Markierungen entfernen
        for (javafx.scene.Node node : handKartenBox.getChildren()) {
            if (node instanceof VBox) {
                VBox card = (VBox) node;
                String style = card.getStyle();
                style = style.replace("-fx-border-color: #FF6B6B;", "");
                style = style.replace("-fx-border-width: 4;", "-fx-border-width: 2.5;");
                card.setStyle(style);
                card.setEffect(null);
            }
        }

        // Ausgewählte Karte markieren
        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            javafx.scene.Node selected = handKartenBox.getChildren().get(index);
            if (selected instanceof VBox) {
                VBox card = (VBox) selected;
                card.setStyle(card.getStyle() + " -fx-border-color: #FF6B6B; -fx-border-width: 4;");

                // Glow-Effekt (Pulsieren)
                Glow glow = new Glow(0.5);
                card.setEffect(glow);
                Timeline pulse = new Timeline(
                        new KeyFrame(Duration.ZERO, new KeyValue(glow.levelProperty(), 0.3)),
                        new KeyFrame(Duration.millis(500), new KeyValue(glow.levelProperty(), 0.8)),
                        new KeyFrame(Duration.millis(1000), new KeyValue(glow.levelProperty(), 0.3))
                );
                pulse.setCycleCount(Timeline.INDEFINITE);
                pulse.play();
            }
        }
    }

    /**
     * Entfernt eine Karte aus der Hand (nach dem Ausspielen).
     *
     * @param index Der Index der zu entfernenden Karte
     */
    public void removeCardFromHand(int index) {
        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            javafx.scene.Node card = handKartenBox.getChildren().get(index);

            // Ausblend-Animation
            FadeTransition fade = new FadeTransition(Duration.millis(300), card);
            fade.setFromValue(1);
            fade.setToValue(0);
            fade.setOnFinished(e -> handKartenBox.getChildren().remove(card));
            fade.play();

            updateKartenAnzahl();
        }
    }

    /**
     * Aktiviert oder deaktiviert alle Karten (während des Wartens).
     *
     * @param disabled true = Karten können nicht angeklickt werden
     */
    public void disableCards(boolean disabled) {
        handKartenBox.setDisable(disabled);
        for (javafx.scene.Node card : handKartenBox.getChildren()) {
            card.setOpacity(disabled ? 0.5 : 1.0);
        }
    }

    /**
     * Zeigt einen Bestätigungsdialog für die Kartenauswahl an.
     *
     * @param kartenName Der Name der gewählten Karte
     * @param onConfirm Die Aktion bei Bestätigung
     */
    public void showConfirmationDialog(String kartenName, Runnable onConfirm) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Karte bestätigen");
        alert.setHeaderText("Möchten Sie diese Karte spielen?");
        alert.setContentText("Gewählte Karte: " + kartenName);

        ButtonType jaButton = new ButtonType("Ja", ButtonBar.ButtonData.YES);
        ButtonType neinButton = new ButtonType("Nein", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(jaButton, neinButton);

        alert.showAndWait().ifPresent(response -> {
            if (response == jaButton && onConfirm != null) {
                onConfirm.run();
            }
        });
    }

    /**
     * Zeigt eine Fehlermeldung an.
     *
     * @param message Die Fehlermeldung
     */
    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fehler");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Zeigt eine Informationsmeldung an.
     *
     * @param message Die Informationsmeldung
     */
    public void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Aktualisiert die Punkteanzeige.
     *
     * @param punkte Die neuen Punkte
     */
    public void updatePunkte(int punkte) {
        punkteLabel.setText("🏆 " + punkte);
    }

    /**
     * Aktualisiert die Rundenanzeige.
     *
     * @param runde Die aktuelle Runde (1-3)
     */
    public void updateRunde(int runde) {
        rundeLabel.setText("Runde " + runde);
    }

    /**
     * Aktualisiert den Timer.
     *
     * @param sekunden Verbleibende Sekunden
     */
    public void updateTimer(int sekunden) {
        timerLabel.setText(sekunden + "s");
        double progress = (double) sekunden / MAX_TIMER;
        timerProgress.setProgress(progress);

        // Farbwechsel je nach Zeit
        if (sekunden <= 5) {
            timerProgress.setStyle("-fx-progress-color: #E74C3C;");
        } else if (sekunden <= 10) {
            timerProgress.setStyle("-fx-progress-color: #F39C12;");
        } else {
            timerProgress.setStyle("-fx-progress-color: #2ECC71;");
        }
    }

    /**
     * Fügt eine Chat-Nachricht hinzu.
     *
     * @param sender Der Absender der Nachricht
     * @param text Der Nachrichtentext
     * @param timestamp Der Zeitstempel der Nachricht
     */
    public void addChatMessage(String sender, String text, String timestamp) {
        Label msg = new Label("[" + timestamp + "] " + sender + ": " + text);
        msg.setStyle("-fx-text-fill: #4A4A4A; -fx-wrap-text: true; -fx-padding: 2; -fx-font-size: 12px;");
        if (sender.equals("System")) {
            msg.setStyle("-fx-text-fill: #9B9B9B; -fx-font-style: italic; -fx-font-size: 12px;");
        }
        chatMessagesBox.getChildren().add(msg);
        chatScrollPane.setVvalue(1.0);
    }

    /**
     * Zeigt das Fenster an.
     */
    public void show() {
        stage.show();
    }

    /**
     * Schließt das Fenster.
     */
    public void close() {
        stage.close();
    }

    /**
     * Gibt das Hauptfenster zurück.
     *
     * @return Das Stage-Objekt
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Setzt die Anzahl der Karten in der Hand.
     *
     * @param anzahl Die neue Anzahl
     */
    public void setKartenAnzahl(int anzahl) {
        kartenAnzahlLabel.setText("(" + anzahl + " Karten)");
    }

    /**
     * Aktualisiert den Titel der Hand.
     *
     * @param text Der neue Titel
     */
    public void updateHandTitle(String text) {
        handTitleLabel.setText(text);
    }
}