package org.sushi.client.gui;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.sushi.client.audio.MusicPlayer;
import org.sushi.client.audio.SoundManager;
import org.sushi.client.controller.SpielController;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.model.Karte;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Die Haupt-View-Klasse für das Spiel Sushi Go!.
 *
 * Diese Klasse ist verantwortlich für die gesamte grafische Darstellung
 * des Spiels, einschließlich:
 * - Anzeige der Handkarten des Spielers
 * - Anzeige der Gegner mit ihren Avataren
 * - Anzeige der ausgespielten Karten (Auslage)
 * - Timer-Anzeige
 * - Chat-Funktion
 * - Punkte- und Rundenanzeige
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class SpielView {

    // ============================================================
    // FELDER
    // ============================================================

    /** Die Hauptbühne der Anwendung */
    private final Stage stage;

    /** Der Controller für die Spiel-Logik */
    private final SpielController controller;

    // Header-Elemente
    private Label rundeLabel;
    private Label punkteLabel;
    private Label timerLabel;
    private HBox timerBox;
    private ProgressIndicator timerProgress;

    // Spiel-Elemente
    private HBox handKartenBox;
    private HBox gegnerBox;
    private FlowPane auslageBox;
    private Label kartenAnzahlLabel;
    private Label handTitleLabel;

    // Chat-Elemente
    private VBox chatMessagesBox;
    private ScrollPane chatScrollPane;
    private TextField chatInputField;

    // Timer
    private Timeline timerTimeline;
    private int timerSeconds = 30;
    private static final int MAX_TIMER = 30;

    // Farben für verschiedene Spieler
    private static final Map<String, Color> playerColors = new HashMap<>();
    static {
        playerColors.put("jenner", Color.web("#FF6B6B"));   // Rot
        playerColors.put("michel", Color.web("#4ECDC4"));   // Türkis
        playerColors.put("Bot_3", Color.web("#9B59B6"));    // Violett
        playerColors.put("yann", Color.web("#F39C12"));     // Orange
        playerColors.put("spieler1", Color.web("#2ECC71")); // Grün
        playerColors.put("default", Color.web("#D2691E"));  // Braun
    }

    // Caches für Bilder
    private static final Map<String, Image> imageCache = new HashMap<>();
    private static final Map<String, Image> iconCache = new HashMap<>();
    private static final Map<String, String> cardTooltips = new HashMap<>();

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

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    /**
     * Konstruktor für die SpielView.
     *
     * @param stage Die Hauptbühne der Anwendung
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param session Die Client-Session
     * @param spieler Der aktuell eingeloggte Spieler
     * @param raumName Der Name des Spielraums
     */
    public SpielView(Stage stage, ClientVerbindung verbindung,
                     ClientSession session, SpielerDTO spieler, String raumName) {
        this.stage = stage;
        this.controller = new SpielController();
        this.controller.init(verbindung, session, spieler, raumName);
        this.controller.setView(this);
        initUI();

        stage.setMaximized(true);
        addAudioControl();

        Platform.runLater(() -> {
            addTestCards();
            startTimer();
            MusicPlayer.getInstance().play(MusicPlayer.MusicType.GAME);
        });
    }

    // ============================================================
    // UI-INITIALISIERUNG
    // ============================================================

    /**
     * Initialisiert die gesamte Benutzeroberfläche.
     */
    private void initUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #FFF8E7, #FFEFE6);");

        HBox header = createHeader();
        mainLayout.setTop(header);

        VBox centerBox = createCenterBox();
        mainLayout.setCenter(centerBox);

        VBox rightPanel = createChatPanel();
        rightPanel.setPrefWidth(250);
        mainLayout.setRight(rightPanel);

        Scene scene = new Scene(mainLayout, 1100, 750);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Spiel");
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
    }

    /**
     * Fügt die Audio-Steuerung zur Oberfläche hinzu.
     */
    private void addAudioControl() {
        Button audioButton = new Button("🔊");
        audioButton.setStyle("-fx-background-color: transparent; -fx-font-size: 20px; -fx-cursor: hand; -fx-padding: 5;");
        audioButton.setOnAction(e -> {
            MusicPlayer.getInstance().toggleMute();
            SoundManager.getInstance().toggleMute();
            boolean muted = MusicPlayer.getInstance().isMuted();
            audioButton.setText(muted ? "🔇" : "🔊");
            if (!muted) {
                SoundManager.getInstance().play(SoundManager.SoundType.BUTTON_CLICK);
            }
        });
    }

    // ============================================================
    // HEADER
    // ============================================================

    /**
     * Erstellt den Kopfbereich der Spielansicht.
     *
     * @return Die zusammengebaute HBox für den Header
     */
    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 20, 12, 20));
        header.setStyle("-fx-background-color: #FFEFE6; -fx-border-color: #FF6B6B; -fx-border-width: 3 0 3 0;");

        Button backBtn = createIconButton("/images/Icons/back.png", 28, 28);
        backBtn.setOnAction(e -> controller.onLeaveGame());

        ImageView sushiIcon = loadIcon("/images/Icons/sushi.png", 28, 28);
        Label titleLabel = new Label("SUSHI GO!");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");

        HBox titleBox = new HBox(8);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        if (sushiIcon != null) titleBox.getChildren().add(sushiIcon);
        titleBox.getChildren().add(titleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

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

        rundeLabel = new Label("Runde 1");
        rundeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #D2691E; -fx-background-color: white; -fx-padding: 4 14; -fx-background-radius: 20;");

        punkteLabel = new Label("🏆 0");
        punkteLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B; -fx-background-color: white; -fx-padding: 4 14; -fx-background-radius: 20;");

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        Button leaveBtn = createIconButton("/images/Icons/quit.png", 24, 24);
        leaveBtn.setOnAction(e -> controller.onLeaveGame());

        header.getChildren().addAll(backBtn, titleBox, spacer, timerContainer, rundeLabel, punkteLabel, spacer2, leaveBtn);
        return header;
    }

    /**
     * Erstellt einen Icon-Button für den Header.
     *
     * @param path Der Pfad zum Icon-Bild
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
            btn.setText("←");
            btn.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #D2691E; -fx-background-color: transparent; -fx-cursor: hand;");
        }
        return btn;
    }

    // ============================================================
    // CENTER - SPIELBEREICH
    // ============================================================

    /**
     * Erstellt den zentralen Spielbereich mit Gegnern, Auslage und Hand.
     *
     * @return Die zusammengebaute VBox für den Mittelbereich
     */
    private VBox createCenterBox() {
        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.TOP_CENTER);
        centerBox.setPadding(new Insets(15, 20, 20, 20));
        centerBox.setVgrow(centerBox, Priority.ALWAYS);

        // Gegner-Bereich
        gegnerBox = new HBox(15);
        gegnerBox.setAlignment(Pos.CENTER);
        gegnerBox.setStyle("-fx-padding: 8; -fx-background-color: rgba(255,244,235,0.5); -fx-background-radius: 12; -fx-border-color: #FFE4B5; -fx-border-radius: 12;");
        gegnerBox.setMinHeight(80);
        gegnerBox.setMaxHeight(150);

        Label noGegner = new Label("👥 Gegner werden hier angezeigt");
        noGegner.setStyle("-fx-text-fill: #999; -fx-font-size: 13px;");
        gegnerBox.getChildren().add(noGegner);

        // Auslage-Bereich
        VBox auslageContainer = new VBox(8);
        auslageContainer.setAlignment(Pos.CENTER);
        auslageContainer.setStyle("-fx-padding: 12; -fx-background-color: rgba(255,244,235,0.5); -fx-background-radius: 12; -fx-border-color: #FFE4B5; -fx-border-radius: 12;");

        Label auslageTitle = new Label("🃏 Ausgespielte Karten");
        auslageTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 14px; -fx-font-weight: bold;");

        auslageBox = new FlowPane(10, 10);
        auslageBox.setAlignment(Pos.CENTER);
        auslageBox.setMinHeight(100);
        auslageBox.setStyle("-fx-padding: 10; -fx-background-color: rgba(255,255,255,0.4); -fx-background-radius: 10;");

        ScrollPane auslageScroll = new ScrollPane(auslageBox);
        auslageScroll.setFitToWidth(true);
        auslageScroll.setPrefHeight(150);
        auslageScroll.setMaxHeight(200);
        auslageScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border: none;");

        auslageContainer.getChildren().addAll(auslageTitle, auslageScroll);

        // Hand-Bereich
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

    // ============================================================
    // AUSLAGE
    // ============================================================

    /**
     * Fügt eine Karte zur Auslage hinzu.
     *
     * @param spielerName Der Name des Spielers, der die Karte gespielt hat
     * @param cardName Der Name der Karte
     * @param typ Der Kartentyp
     */
    public void addCardToAuslage(String spielerName, String cardName, String typ) {
        SoundManager.getInstance().play(SoundManager.SoundType.CARD_REVEAL);

        Color playerColor = playerColors.getOrDefault(spielerName, playerColors.get("default"));
        VBox card = createAuslageCard(cardName, typ, spielerName, playerColor);

        // Animation beim Hinzufügen
        card.setScaleX(0.5);
        card.setScaleY(0.5);
        card.setOpacity(0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(400), card);
        scale.setFromX(0.5);
        scale.setFromY(0.5);
        scale.setToX(1);
        scale.setToY(1);

        FadeTransition fade = new FadeTransition(Duration.millis(400), card);
        fade.setFromValue(0);
        fade.setToValue(1);

        ParallelTransition enterAnim = new ParallelTransition(scale, fade);
        enterAnim.play();

        auslageBox.getChildren().add(card);
    }

    /**
     * Erstellt eine Karte für die Auslage.
     *
     * @param cardName Der Name der Karte
     * @param typ Der Kartentyp
     * @param spielerName Der Name des Spielers
     * @param playerColor Die Farbe des Spielers
     * @return Die erstellte Karten-VBox
     */
    private VBox createAuslageCard(String cardName, String typ, String spielerName, Color playerColor) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(8, 10, 6, 10));
        card.setPrefWidth(90);
        card.setPrefHeight(120);
        card.setStyle(String.format(
                "-fx-background-color: white; -fx-background-radius: 10; " +
                        "-fx-border-color: %s; -fx-border-width: 3; -fx-border-radius: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 8, 0, 0, 2);",
                toHex(playerColor)
        ));

        Tooltip tooltip = new Tooltip(cardTooltips.getOrDefault(typ.toLowerCase(), "Karte: " + cardName));
        tooltip.setStyle("-fx-font-size: 11px; -fx-background-color: #333; -fx-text-fill: white; -fx-background-radius: 5;");
        Tooltip.install(card, tooltip);

        Image cardImage = loadCardImage(typ);
        if (cardImage != null) {
            ImageView imageView = new ImageView(cardImage);
            imageView.setFitWidth(55);
            imageView.setFitHeight(55);
            imageView.setPreserveRatio(true);
            card.getChildren().add(imageView);
        }

        Label nameLabel = new Label(cardName);
        nameLabel.setStyle("-fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: #333; -fx-text-alignment: center;");
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(80);
        card.getChildren().add(nameLabel);

        Label playerLabel = new Label("👤 " + spielerName);
        playerLabel.setStyle(String.format(
                "-fx-font-size: 9px; -fx-text-fill: %s; -fx-font-weight: bold;",
                toHex(playerColor)
        ));
        playerLabel.setMaxWidth(80);
        playerLabel.setWrapText(true);
        card.getChildren().add(playerLabel);

        return card;
    }

    /**
     * Konvertiert eine JavaFX-Farbe in einen Hex-String.
     *
     * @param color Die JavaFX-Farbe
     * @return Der Hex-String (z.B. #FF6B6B)
     */
    private String toHex(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255)
        );
    }

    /**
     * Leert die Auslage.
     */
    public void clearAuslage() {
        auslageBox.getChildren().clear();
    }

    /**
     * Zeigt alle aufgedeckten Karten mit Animation an.
     *
     * @param alleKarten Map mit Spielernamen und ihren Karten
     */
    public void showRevealedCards(Map<String, String> alleKarten) {
        Platform.runLater(() -> {
            clearAuslage();
            SoundManager.getInstance().play(SoundManager.SoundType.CARD_REVEAL);

            int delay = 0;
            for (Map.Entry<String, String> entry : alleKarten.entrySet()) {
                String spielerName = entry.getKey();
                String kartenName = entry.getValue();
                String typ = getKartenTypFromName(kartenName);

                Timeline timeline = new Timeline(
                        new KeyFrame(Duration.millis(delay), e -> {
                            addCardToAuslage(spielerName, kartenName, typ);
                        })
                );
                timeline.play();
                delay += 250;
            }

            addChatMessage("System", "🃏 Alle Karten wurden aufgedeckt!", "Jetzt");
        });
    }

    // ============================================================
    // CHAT
    // ============================================================

    /**
     * Erstellt das Chat-Panel auf der rechten Seite.
     *
     * @return Die zusammengebaute VBox für den Chat
     */
    private VBox createChatPanel() {
        VBox chatPanel = new VBox(8);
        chatPanel.setPadding(new Insets(10));
        chatPanel.setStyle("-fx-background-color: linear-gradient(to bottom, #FFEFE6, #FFE4D0); -fx-border-color: #FF6B6B; -fx-border-width: 0 0 0 2;");

        Label chatTitle = new Label("💬 Chat");
        chatTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 14px; -fx-font-weight: bold;");

        chatMessagesBox = new VBox(4);
        chatMessagesBox.setPadding(new Insets(8));
        chatMessagesBox.setStyle("-fx-background-color: rgba(255,255,255,0.7); -fx-background-radius: 8;");

        chatScrollPane = new ScrollPane(chatMessagesBox);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setPrefHeight(350);
        chatScrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);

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

    // ============================================================
    // ICONS & BILDER
    // ============================================================

    /**
     * Lädt ein Icon-Bild aus den Ressourcen.
     *
     * @param path Der Pfad zum Bild
     * @param width Die gewünschte Breite
     * @param height Die gewünschte Höhe
     * @return Das ImageView-Objekt oder null bei Fehler
     */
    private ImageView loadIcon(String path, int width, int height) {
        try {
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
            return null;
        }
    }

    /**
     * Lädt ein Kartenbild aus den Ressourcen.
     *
     * @param typ Der Kartentyp
     * @return Das Image-Objekt oder null bei Fehler
     */
    private Image loadCardImage(String typ) {
        String path = "/images/Karten/" + typ.toLowerCase() + ".png";

        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        try {
            var url = getClass().getResourceAsStream(path);
            if (url == null) {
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

    // ============================================================
    // KARTEN
    // ============================================================

    /**
     * Erstellt eine Kartenansicht für die Hand oder die Auslage.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp
     * @param wert Der Punktwert der Karte
     * @param isHandCard Ob die Karte in der Hand angezeigt wird
     * @return Die erstellte Karten-VBox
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
            card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-cursor: hand;");
            card.setEffect(shadow);
            card.setPrefWidth(95);
            card.setPrefHeight(135);

            Tooltip tooltip = new Tooltip(cardTooltips.getOrDefault(typ.toLowerCase(), "Karte: " + name));
            tooltip.setStyle("-fx-font-size: 11px; -fx-background-color: #333; -fx-text-fill: white; -fx-background-radius: 5;");
            Tooltip.install(card, tooltip);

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

            card.setOnMouseClicked(e -> {
                RotateTransition rotate = new RotateTransition(Duration.millis(300), card);
                rotate.setByAngle(360);
                rotate.setCycleCount(1);
                rotate.play();
                SoundManager.getInstance().play(SoundManager.SoundType.CARD_SELECT);
            });

        } else {
            card.setStyle("-fx-background-color: #FFE4B5; -fx-background-radius: 8; -fx-border-color: " + borderColor + "; -fx-border-width: 2;");
            card.setPrefWidth(75);
            card.setPrefHeight(100);
            card.setOpacity(0);

            FadeTransition fadeIn = new FadeTransition(Duration.millis(500), card);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();
        }

        Image cardImage = loadCardImage(typ);
        if (cardImage != null) {
            ImageView imageView = new ImageView(cardImage);
            imageView.setFitWidth(isHandCard ? 65 : 50);
            imageView.setFitHeight(isHandCard ? 65 : 50);
            imageView.setPreserveRatio(true);
            card.getChildren().add(imageView);
        }

        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: " + (isHandCard ? "10px" : "9px") +
                "; -fx-font-weight: bold; -fx-text-fill: #4A4A4A;");
        card.getChildren().add(nameLabel);

        if (wert > 0) {
            Label wertLabel = new Label("⭐" + wert);
            wertLabel.setStyle("-fx-font-size: " + (isHandCard ? "10px" : "8px") +
                    "; -fx-text-fill: #FF6B6B; -fx-font-weight: bold;");
            card.getChildren().add(wertLabel);
        }

        if (isHandCard) {
            card.setStyle(card.getStyle() + " -fx-border-color: " + borderColor + "; -fx-border-width: 2.5; -fx-border-radius: 10;");
        }

        return card;
    }

    /**
     * Bestimmt die Randfarbe basierend auf dem Kartentyp.
     *
     * @param typ Der Kartentyp
     * @return Der Hex-String der Farbe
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

    // ============================================================
    // TIMER
    // ============================================================

    /**
     * Startet den Timer für den aktuellen Zug.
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

            if (timerSeconds <= 5) {
                timerProgress.setStyle("-fx-progress-color: #E74C3C;");
                timerBox.setStyle("-fx-background-color: #FF6B6B; -fx-background-radius: 20; -fx-padding: 4 12;");
                timerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
            } else if (timerSeconds <= 10) {
                timerProgress.setStyle("-fx-progress-color: #F39C12;");
            }

            if (timerSeconds <= 0) {
                timerTimeline.stop();
            }
        }));
        timerTimeline.setCycleCount(Timeline.INDEFINITE);
        timerTimeline.play();
    }

    /**
     * Setzt den Timer zurück.
     */
    public void resetTimer() {
        if (timerTimeline != null) {
            timerTimeline.stop();
        }
        startTimer();
    }

    // ============================================================
    // AVATAR & GEGNER - AMÉLIORÉ AVEC FALLBACK
    // ============================================================

    /**
     * Lädt einen Avatar aus den Ressourcen.
     * Versucht mehrere Pfade, falls der erste nicht funktioniert.
     *
     * @param avatarPath Der Pfad zum Avatar-Bild
     * @return Das ImageView-Objekt oder null bei Fehler
     */
    private ImageView loadAvatar(String avatarPath) {
        if (avatarPath == null || avatarPath.isEmpty()) {
            return null;
        }

        // Prüfen, ob das Bild bereits im Cache ist
        if (iconCache.containsKey(avatarPath)) {
            Image image = iconCache.get(avatarPath);
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(45);
            imageView.setFitHeight(45);
            imageView.setPreserveRatio(true);
            return imageView;
        }

        // Verschiedene Pfade ausprobieren
        String[] pathsToTry = {
                avatarPath,  // Originalpfad
                "/images/Avatars/" + avatarPath.substring(avatarPath.lastIndexOf("/") + 1),  // Nur Dateiname
                "/images/Avatars/" + avatarPath.replace("images/Avatars/", "").replace("/", ""),  // Ohne Pfad
                "/images/Avatars/a1.png",   // Fallback 1
                "/images/Avatars/bot.png"   // Fallback 2 (für Bots)
        };

        for (String path : pathsToTry) {
            try {
                var url = getClass().getResourceAsStream(path);
                if (url != null) {
                    Image image = new Image(url);
                    iconCache.put(avatarPath, image);

                    ImageView imageView = new ImageView(image);
                    imageView.setFitWidth(45);
                    imageView.setFitHeight(45);
                    imageView.setPreserveRatio(true);
                    System.out.println("Avatar geladen: " + path);
                    return imageView;
                }
            } catch (Exception e) {
                // Mit dem nächsten Pfad fortfahren
            }
        }

        System.err.println("Avatar nicht gefunden für: " + avatarPath);
        return null;
    }

    /**
     * Erstellt einen Avatar-Node mit Fallback auf Initialen.
     *
     * @param avatarPath Der Pfad zum Avatar-Bild
     * @param spielerName Der Name des Spielers (für Fallback)
     * @return Der Avatar-Node (ImageView oder StackPane mit Initialen)
     */
    private Node createAvatarNode(String avatarPath, String spielerName) {
        // 1. Versuche, den Avatar zu laden
        ImageView avatarView = loadAvatar(avatarPath);
        if (avatarView != null) {
            avatarView.setFitWidth(45);
            avatarView.setFitHeight(45);
            avatarView.setPreserveRatio(true);

            // Runde Form für den Avatar
            Circle clip = new Circle(22.5, 22.5, 22.5);
            avatarView.setClip(clip);
            return avatarView;
        }

        // 2. Fallback: Kreis mit Initialen
        Circle circle = new Circle(22.5);
        circle.setFill(Color.web("#FFE4B5"));
        circle.setStroke(Color.web("#D2691E"));
        circle.setStrokeWidth(2);

        String initials = getInitials(spielerName);
        Text text = new Text(initials);
        text.setFont(Font.font("Poppins", FontWeight.BOLD, 16));
        text.setFill(Color.web("#D2691E"));
        text.setTextAlignment(TextAlignment.CENTER);

        StackPane stack = new StackPane();
        stack.getChildren().addAll(circle, text);
        stack.setPrefSize(45, 45);
        stack.setMaxSize(45, 45);

        // Tooltip mit dem Spielernamen
        Tooltip tooltip = new Tooltip(spielerName);
        Tooltip.install(stack, tooltip);

        return stack;
    }

    /**
     * Extrahiert die Initialen aus einem Namen.
     *
     * @param name Der vollständige Name
     * @return Die Initialen (maximal 2 Buchstaben)
     */
    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.split(" ");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    /**
     * Setzt die Liste der Gegner mit ihren Avataren.
     *
     * @param gegnerList Die Liste der Gegner als SpielerDTO
     * @param kartenProSpieler Die Anzahl der Karten pro Spieler
     */
    public void setGegner(List<SpielerDTO> gegnerList, int kartenProSpieler) {
        Platform.runLater(() -> {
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
                gegnerCard.setStyle(
                        "-fx-background-color: white; " +
                                "-fx-background-radius: 12; " +
                                "-fx-padding: 8 12; " +
                                "-fx-border-color: #D2691E; " +
                                "-fx-border-radius: 12; " +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 4, 0.1, 0, 2);"
                );
                gegnerCard.setMinWidth(80);
                gegnerCard.setMaxWidth(100);

                // === AVATAR MIT FALLBACK ===
                Node avatarNode = createAvatarNode(spieler.avatarPath(), spieler.benutzername());
                gegnerCard.getChildren().add(avatarNode);

                // Debug-Ausgabe
                System.out.println("Gegner: " + spieler.benutzername() +
                        " | Avatar: " + spieler.avatarPath());

                // Spielername
                Label nameLabel = new Label(spieler.benutzername());
                nameLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #4A4A4A; -fx-text-alignment: center;");
                nameLabel.setWrapText(true);
                nameLabel.setMaxWidth(80);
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
        });
    }

    // ============================================================
    // ÖFFENTLICHE METHODEN
    // ============================================================

    /**
     * Fügt eine Karte zur Hand des Spielers hinzu.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp
     * @param wert Der Punktwert
     * @param onAction Die Aktion beim Klicken
     */
    public void addCardToHand(String name, String typ, int wert, Runnable onAction) {
        VBox card = createCardView(name, typ, wert, true);
        card.setOnMouseClicked(e -> {
            if (onAction != null) onAction.run();
        });
        handKartenBox.getChildren().add(card);
        updateKartenAnzahl();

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
     * Aktualisiert die Anzeige der Kartenanzahl.
     */
    public void updateKartenAnzahl() {
        int count = handKartenBox.getChildren().size();
        kartenAnzahlLabel.setText("(" + count + " Karten)");
    }

    /**
     * Fügt Testkarten zur Hand hinzu (für Debugging).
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
     * Markiert eine Karte als ausgewählt.
     *
     * @param index Der Index der Karte in der Hand
     */
    public void markCardAsSelected(int index) {
        clearCardSelection();

        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            javafx.scene.Node selected = handKartenBox.getChildren().get(index);
            if (selected instanceof VBox) {
                VBox card = (VBox) selected;
                card.setStyle(card.getStyle() + " -fx-border-color: #FF6B6B; -fx-border-width: 4;");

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
     * Entfernt eine Karte aus der Hand.
     *
     * @param index Der Index der zu entfernenden Karte
     */
    public void removeCardFromHand(int index) {
        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            javafx.scene.Node card = handKartenBox.getChildren().get(index);

            FadeTransition fade = new FadeTransition(Duration.millis(300), card);
            fade.setFromValue(1);
            fade.setToValue(0);
            fade.setOnFinished(e -> handKartenBox.getChildren().remove(card));
            fade.play();

            updateKartenAnzahl();
        }
    }

    /**
     * Aktiviert oder deaktiviert die Karten in der Hand.
     *
     * @param disabled true zum Deaktivieren, false zum Aktivieren
     */
    public void disableCards(boolean disabled) {
        handKartenBox.setDisable(disabled);
        for (javafx.scene.Node card : handKartenBox.getChildren()) {
            card.setOpacity(disabled ? 0.5 : 1.0);
        }
    }

    /**
     * Zeigt einen Bestätigungsdialog für die Kartenauswahl.
     *
     * @param kartenName Der Name der ausgewählten Karte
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
     * @param runde Die neue Rundennummer
     */
    public void updateRunde(int runde) {
        rundeLabel.setText("Runde " + runde);
    }

    /**
     * Aktualisiert die Timer-Anzeige.
     *
     * @param sekunden Die verbleibenden Sekunden
     */
    public void updateTimer(int sekunden) {
        timerLabel.setText(sekunden + "s");
        double progress = (double) sekunden / MAX_TIMER;
        timerProgress.setProgress(progress);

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
     * @param sender Der Absender
     * @param text Der Nachrichtentext
     * @param timestamp Der Zeitstempel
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
     * Zeigt die Spielansicht an.
     */
    public void show() {
        stage.show();
    }

    /**
     * Schließt die Spielansicht.
     */
    public void close() {
        MusicPlayer.getInstance().stop();
        stage.close();
    }

    /**
     * Gibt die Hauptbühne zurück.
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

    // ============================================================
    // KARTENWEITERGABE - ANIMATIONEN
    // ============================================================

    /**
     * Aktualisiert die Hand mit neuen Karten.
     *
     * @param karten Die neue Liste der Karten
     */
    public void updateHand(List<Karte> karten) {
        Platform.runLater(() -> {
            clearHand();
            for (int i = 0; i < karten.size(); i++) {
                Karte karte = karten.get(i);
                final int index = i;
                String name = karte.getName();
                String typ = getKartenTypFromName(name);
                int wert = getKartenWertFromName(name);

                addCardToHand(name, typ, wert, () -> {
                    if (controller != null) {
                        controller.onCardSelected(index, name);
                    }
                });
            }
            setKartenAnzahl(karten.size());
        });
    }

    /**
     * Zeigt die Animatio für die Kartenweitergabe an.
     */
    public void showPassingAnimation() {
        Platform.runLater(() -> {
            SoundManager.getInstance().play(SoundManager.SoundType.CARD_PASS);

            disableCards(true);
            addChatMessage("System", "🔄 Karten werden weitergegeben...", "Jetzt");

            handKartenBox.setStyle("-fx-background-color: rgba(255,228,181,0.5); -fx-background-radius: 10; -fx-padding: 10;");

            Timeline pulse = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(handKartenBox.opacityProperty(), 0.5)),
                    new KeyFrame(Duration.millis(500), new KeyValue(handKartenBox.opacityProperty(), 1.0)),
                    new KeyFrame(Duration.millis(1000), new KeyValue(handKartenBox.opacityProperty(), 0.5))
            );
            pulse.setCycleCount(3);
            pulse.play();
        });
    }

    /**
     * Blendet die Animation für die Kartenweitergabe aus.
     */
    public void hidePassingAnimation() {
        Platform.runLater(() -> {
            disableCards(false);
            handKartenBox.setStyle("-fx-background-color: rgba(255,255,255,0.3); -fx-background-radius: 10; -fx-padding: 10;");
        });
    }

    /**
     * Wird aufgerufen, wenn das Spiel endet.
     *
     * @param gewinner Der Name des Gewinners
     */
    public void onGameEnd(String gewinner) {
        Platform.runLater(() -> {
            SoundManager.getInstance().play(SoundManager.SoundType.GAME_END);
            addChatMessage("System", "🎉 Spiel beendet! Gewinner: " + gewinner + " 🎉", "");
            disableCards(true);
            showInfo("Spiel beendet! Gewinner: " + gewinner);
            MusicPlayer.getInstance().play(MusicPlayer.MusicType.WIN);
        });
    }

    // ============================================================
    // HILFSMETHODEN
    // ============================================================

    /**
     * Bestimmt den Kartentyp anhand des Namens.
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
     * Bestimmt den Punktwert einer Karte anhand des Namens.
     *
     * @param kartenName Der Name der Karte
     * @return Der Punktwert
     */
    private int getKartenWertFromName(String kartenName) {
        String name = kartenName.toLowerCase();
        if (name.contains("lachs")) return 2;
        if (name.contains("thunfisch")) return 3;
        if (name.contains("ei")) return 1;
        return 0;
    }

    /**
     * Prüft, ob der Spieler noch Karten hat.
     *
     * @return true, wenn noch Karten vorhanden sind
     */
    public boolean hatKarten() {
        return !handKartenBox.getChildren().isEmpty();
    }

    /**
     * Gibt die Anzahl der Karten in der Hand zurück.
     *
     * @return Die Anzahl der Karten
     */
    public int getKartenAnzahl() {
        return handKartenBox.getChildren().size();
    }

    /**
     * Löscht die Markierung aller Karten.
     */
    public void clearCardSelection() {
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
    }
}