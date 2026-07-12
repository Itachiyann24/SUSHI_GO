package org.sushi.client.gui;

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
import org.sushi.client.audio.MusicPlayer;
import org.sushi.client.audio.SoundManager;
import org.sushi.client.controller.SpielController;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.model.Karte;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * View-Klasse für das Spiel.
 *
 * @author SEP Gruppe 06
 * @version 13.0 - Mit Spielende-Anzeige
 */
public class SpielView {

    // ============================================================
    // FELDER
    // ============================================================

    private final Stage stage;
    private final SpielController controller;

    private Label rundeLabel;
    private Label punkteLabel;
    private Label timerLabel;
    private HBox timerBox;
    private ProgressIndicator timerProgress;

    private HBox handKartenBox;
    private HBox gegnerBox;
    private FlowPane auslageBox;
    private Label kartenAnzahlLabel;
    private Label handTitleLabel;

    private VBox chatMessagesBox;
    private ScrollPane chatScrollPane;
    private TextField chatInputField;

    private int timerSeconds = 30;
    private static final int MAX_TIMER = 30;
    private boolean timerRunning = false;
    private int lastSyncedTimerValue = -1;

    private static final Map<String, Image> imageCache = new HashMap<>();
    private static final Map<String, Image> iconCache = new HashMap<>();
    private static final Map<String, String> cardTooltips = new HashMap<>();

    private static final DateTimeFormatter CHAT_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    public SpielView(Stage stage, ClientVerbindung verbindung,
                     ClientSession session, SpielerDTO spieler, String raumName,
                     SpielController controller, ChatClientService chatClientService) {
        this.stage = stage;
        this.controller = controller;
        this.controller.init(verbindung, session, spieler, raumName, chatClientService);
        this.controller.setView(this);

        initTooltips();
        initUI();

        stage.setMaximized(true);

        Platform.runLater(() -> {
            startSynchronizedTimer();
            MusicPlayer.getInstance().play(MusicPlayer.MusicType.GAME);
        });
    }

    // ============================================================
    // TOOLTIPS
    // ============================================================

    private void initTooltips() {
        cardTooltips.put("maki", "Maki: 6 Punkte für die meisten Rollen, 3 für die zweitmeisten");
        cardTooltips.put("tempura", "Tempura: 5 Punkte für jedes Paar");
        cardTooltips.put("sashimi", "Sashimi: 10 Punkte für jedes Trio");
        cardTooltips.put("nigiri", "Nigiri: 1-3 Punkte je nach Sorte");
        cardTooltips.put("wasabi", "Wasabi: Verdreifacht den nächsten Nigiri");
        cardTooltips.put("pudding", "Pudding: Bonus am Spielende (+6/-6)");
        cardTooltips.put("staebchen", "Stäbchen: Erlaubt 2 Karten in einem Zug");
        cardTooltips.put("teigtasche", "Teigtasche: 1,3,6,10,15 Punkte progressiv");
    }

    // ============================================================
    // UI-INITIALISIERUNG
    // ============================================================

    private void initUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #FFF8E7, #FFEFE6);");

        HBox header = createHeader();
        mainLayout.setTop(header);

        VBox centerBox = createCenterBox();
        ScrollPane centerScroll = new ScrollPane(centerBox);
        centerScroll.setFitToWidth(true);
        centerScroll.setFitToHeight(true);
        centerScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border: none;");
        mainLayout.setCenter(centerScroll);

        VBox rightPanel = createChatPanel();
        rightPanel.setPrefWidth(200);
        rightPanel.setMinWidth(180);
        rightPanel.setMaxWidth(280);
        mainLayout.setRight(rightPanel);

        Scene scene = new Scene(mainLayout, 1024, 700);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Spiel");
        stage.setMinWidth(800);
        stage.setMinHeight(600);

        stage.widthProperty().addListener((obs, oldVal, newVal) -> resizeCards());
        stage.heightProperty().addListener((obs, oldVal, newVal) -> resizeCards());
    }

    // ============================================================
    // HEADER
    // ============================================================

    private HBox createHeader() {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(8, 15, 8, 15));
        header.setStyle("-fx-background-color: #FFEFE6; -fx-border-color: #FF6B6B; -fx-border-width: 2 0 2 0;");
        header.setPrefHeight(50);

        Button backBtn = createIconButton("/images/Icons/back.png", 24, 24);
        backBtn.setOnAction(e -> controller.onLeaveGame());

        ImageView sushiIcon = loadIcon("/images/Icons/sushi.png", 24, 24);
        Label titleLabel = new Label("SUSHI GO!");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");

        HBox titleBox = new HBox(8);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        if (sushiIcon != null) titleBox.getChildren().add(sushiIcon);
        titleBox.getChildren().add(titleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        timerProgress = new ProgressIndicator(1.0);
        timerProgress.setPrefSize(30, 30);

        timerBox = new HBox(5);
        timerBox.setAlignment(Pos.CENTER);
        timerBox.setStyle("-fx-background-color: #FFE066; -fx-background-radius: 15; -fx-padding: 2 10;");

        timerLabel = new Label("30s");
        timerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333;");
        timerBox.getChildren().add(timerLabel);

        HBox timerContainer = new HBox(8);
        timerContainer.setAlignment(Pos.CENTER);
        timerContainer.getChildren().addAll(timerProgress, timerBox);

        rundeLabel = new Label("Runde 1");
        rundeLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #D2691E; -fx-background-color: white; -fx-padding: 3 12; -fx-background-radius: 15;");

        punkteLabel = new Label("🏆 0");
        punkteLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B; -fx-background-color: white; -fx-padding: 3 12; -fx-background-radius: 15;");

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        Button audioBtn = new Button("🔊");
        audioBtn.setStyle("-fx-background-color: transparent; -fx-font-size: 16px; -fx-cursor: hand; -fx-padding: 3;");
        audioBtn.setOnAction(e -> {
            MusicPlayer.getInstance().toggleMute();
            SoundManager.getInstance().toggleMute();
            audioBtn.setText(MusicPlayer.getInstance().isMuted() ? "🔇" : "🔊");
        });

        Button leaveBtn = createIconButton("/images/Icons/quit.png", 20, 20);
        leaveBtn.setOnAction(e -> controller.onLeaveGame());

        header.getChildren().addAll(backBtn, titleBox, spacer, timerContainer, rundeLabel, punkteLabel, spacer2, audioBtn, leaveBtn);
        return header;
    }

    private Button createIconButton(String path, int width, int height) {
        Button btn = new Button();
        btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 3;");

        ImageView icon = loadIcon(path, width, height);
        if (icon != null) {
            btn.setGraphic(icon);
        } else {
            btn.setText("←");
            btn.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #D2691E; -fx-background-color: transparent; -fx-cursor: hand;");
        }
        return btn;
    }

    // ============================================================
    // CENTER
    // ============================================================

    private VBox createCenterBox() {
        VBox centerBox = new VBox(10);
        centerBox.setAlignment(Pos.TOP_CENTER);
        centerBox.setPadding(new Insets(10, 15, 15, 15));
        centerBox.setVgrow(centerBox, Priority.ALWAYS);

        gegnerBox = new HBox(10);
        gegnerBox.setAlignment(Pos.CENTER);
        gegnerBox.setStyle("-fx-padding: 5; -fx-background-color: rgba(255,244,235,0.5); -fx-background-radius: 10; -fx-border-color: #FFE4B5; -fx-border-radius: 10;");
        gegnerBox.setMinHeight(60);
        gegnerBox.setMaxHeight(100);

        Label noGegner = new Label("👥 Gegner werden hier angezeigt");
        noGegner.setStyle("-fx-text-fill: #999; -fx-font-size: 12px;");
        gegnerBox.getChildren().add(noGegner);

        VBox auslageContainer = new VBox(5);
        auslageContainer.setAlignment(Pos.CENTER);
        auslageContainer.setStyle("-fx-padding: 8; -fx-background-color: rgba(255,244,235,0.5); -fx-background-radius: 10; -fx-border-color: #FFE4B5; -fx-border-radius: 10;");

        Label auslageTitle = new Label("🃏 Ausgespielte Karten");
        auslageTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 12px; -fx-font-weight: bold;");

        auslageBox = new FlowPane(8, 8);
        auslageBox.setAlignment(Pos.CENTER);
        auslageBox.setMinHeight(60);
        auslageBox.setStyle("-fx-padding: 8; -fx-background-color: rgba(255,255,255,0.4); -fx-background-radius: 8;");

        ScrollPane auslageScroll = new ScrollPane(auslageBox);
        auslageScroll.setFitToWidth(true);
        auslageScroll.setPrefHeight(80);
        auslageScroll.setMaxHeight(120);
        auslageScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border: none;");

        auslageContainer.getChildren().addAll(auslageTitle, auslageScroll);

        VBox handContainer = new VBox(5);
        handContainer.setAlignment(Pos.CENTER);
        handContainer.setStyle("-fx-padding: 8; -fx-background-color: rgba(255,244,235,0.5); -fx-background-radius: 10; -fx-border-color: #FFE4B5; -fx-border-radius: 10;");
        VBox.setVgrow(handContainer, Priority.ALWAYS);

        HBox handHeader = new HBox(10);
        handHeader.setAlignment(Pos.CENTER_LEFT);

        handTitleLabel = new Label("🎴 Deine Hand");
        handTitleLabel.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 13px; -fx-font-weight: bold;");

        kartenAnzahlLabel = new Label("(0 Karten)");
        kartenAnzahlLabel.setStyle("-fx-text-fill: #999; -fx-font-size: 11px;");

        handHeader.getChildren().addAll(handTitleLabel, kartenAnzahlLabel);

        handKartenBox = new HBox(6);
        handKartenBox.setAlignment(Pos.CENTER);
        handKartenBox.setMinHeight(100);
        handKartenBox.setStyle("-fx-background-color: rgba(255,255,255,0.3); -fx-background-radius: 10; -fx-padding: 6; -fx-wrap: true;");

        ScrollPane handScroll = new ScrollPane(handKartenBox);
        handScroll.setFitToWidth(true);
        handScroll.setFitToHeight(true);
        handScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border: none;");
        handScroll.setPrefHeight(130);
        VBox.setVgrow(handScroll, Priority.ALWAYS);

        handContainer.getChildren().addAll(handHeader, handScroll);

        centerBox.getChildren().addAll(gegnerBox, auslageContainer, handContainer);
        return centerBox;
    }

    // ============================================================
    // CHAT
    // ============================================================

    private VBox createChatPanel() {
        VBox chatPanel = new VBox(5);
        chatPanel.setPadding(new Insets(8));
        chatPanel.setStyle("-fx-background-color: linear-gradient(to bottom, #FFEFE6, #FFE4D0); -fx-border-color: #FF6B6B; -fx-border-width: 0 0 0 1;");

        Label chatTitle = new Label("💬 Chat");
        chatTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 13px; -fx-font-weight: bold;");

        chatMessagesBox = new VBox(3);
        chatMessagesBox.setPadding(new Insets(5));
        chatMessagesBox.setStyle("-fx-background-color: rgba(255,255,255,0.7); -fx-background-radius: 6;");

        chatScrollPane = new ScrollPane(chatMessagesBox);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setPrefHeight(200);
        chatScrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);

        HBox inputBox = new HBox(5);
        chatInputField = new TextField();
        chatInputField.setPromptText("Nachricht...");
        chatInputField.setStyle("-fx-background-radius: 12; -fx-padding: 4 8; -fx-background-color: white; -fx-border-color: #FFE4B5; -fx-border-radius: 12; -fx-font-size: 11px;");
        HBox.setHgrow(chatInputField, Priority.ALWAYS);

        chatInputField.setOnAction(e -> {
            String text = chatInputField.getText();
            if (text != null && !text.trim().isEmpty()) {
                controller.onSendMessage(text);
                chatInputField.clear();
            }
        });

        Button sendBtn = createIconButton("/images/Icons/send.png", 16, 16);
        sendBtn.setStyle("-fx-background-color: #4ECDC4; -fx-background-radius: 12; -fx-cursor: hand; -fx-padding: 4 8;");
        sendBtn.setOnAction(e -> {
            String text = chatInputField.getText();
            if (text != null && !text.trim().isEmpty()) {
                controller.onSendMessage(text);
                chatInputField.clear();
            }
        });

        inputBox.getChildren().addAll(chatInputField, sendBtn);

        chatPanel.getChildren().addAll(chatTitle, chatScrollPane, inputBox);
        return chatPanel;
    }

    // ============================================================
    // KARTENINTERAKTION
    // ============================================================

    public void updateHand(List<Karte> karten) {
        Platform.runLater(() -> {
            System.out.println("🔥🔥🔥 [VIEW] updateHand AUFGERUFEN !!!");
            System.out.println("   📊 karten = " + karten);
            System.out.println("   📊 karten.size() = " + (karten != null ? karten.size() : "null"));

            handKartenBox.getChildren().clear();

            if (karten == null || karten.isEmpty()) {
                System.out.println("⚠️ [VIEW] Keine Karten empfangen");
                kartenAnzahlLabel.setText("(0 Karten)");
                return;
            }

            for (int i = 0; i < karten.size(); i++) {
                Karte karte = karten.get(i);
                final int index = i;
                String name = karte.getName();
                String typ = getKartenTypFromName(name);
                int wert = getKartenWertFromName(name);

                System.out.println("   📝 Karte " + i + ": " + name + " (" + typ + ")");

                Runnable onCardClick = () -> {
                    System.out.println("🖱️ [VIEW] Karte geklickt: " + name + " (Index: " + index + ")");
                    if (controller != null) {
                        controller.onCardSelected(index, name);
                    } else {
                        System.err.println("❌ [VIEW] controller ist NULL!");
                    }
                };

                VBox card = createCardView(name, typ, wert, true);
                card.setCursor(javafx.scene.Cursor.HAND);
                card.setMouseTransparent(false);
                card.setDisable(false);

                card.setOnMouseClicked(e -> {
                    System.out.println("🖱️ [VIEW] MOUSE CLICK auf: " + name);
                    if (onCardClick != null) {
                        onCardClick.run();
                    }
                });

                card.setOnMouseEntered(e -> {
                    card.setStyle(card.getStyle() + " -fx-scale-x: 1.05; -fx-scale-y: 1.05;");
                    card.setEffect(new DropShadow(10, Color.rgb(255, 107, 107, 0.3)));
                });
                card.setOnMouseExited(e -> {
                    card.setStyle(card.getStyle().replace(" -fx-scale-x: 1.05; -fx-scale-y: 1.05;", ""));
                    card.setEffect(new DropShadow(3, Color.rgb(0, 0, 0, 0.1)));
                });

                handKartenBox.getChildren().add(card);
            }

            kartenAnzahlLabel.setText("(" + karten.size() + " Karten)");
            disableCards(false);
            resizeCards();

            System.out.println("✅ [VIEW] " + karten.size() + " Karten angezeigt");
        });
    }

    public void addCardToHand(String name, String typ, int wert, Runnable onAction) {
        VBox card = createCardView(name, typ, wert, true);
        card.setCursor(javafx.scene.Cursor.HAND);
        card.setMouseTransparent(false);
        card.setDisable(false);

        card.setOnMouseClicked(e -> {
            System.out.println("🖱️ [VIEW] Karte geklickt: " + name);
            if (onAction != null) {
                onAction.run();
            }
        });

        card.setOnMouseEntered(e -> {
            card.setStyle(card.getStyle() + " -fx-scale-x: 1.05; -fx-scale-y: 1.05;");
            card.setEffect(new DropShadow(10, Color.rgb(255, 107, 107, 0.3)));
        });
        card.setOnMouseExited(e -> {
            card.setStyle(card.getStyle().replace(" -fx-scale-x: 1.05; -fx-scale-y: 1.05;", ""));
            card.setEffect(new DropShadow(3, Color.rgb(0, 0, 0, 0.1)));
        });

        handKartenBox.getChildren().add(card);
        updateKartenAnzahl();
        resizeCards();
    }

    public void removeCardFromHand(int index) {
        System.out.println("🗑️ [VIEW] removeCardFromHand: index=" + index +
                ", size=" + handKartenBox.getChildren().size());

        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            Node card = handKartenBox.getChildren().get(index);
            handKartenBox.getChildren().remove(card);
            updateKartenAnzahl();
            resizeCards();
            System.out.println("🗑️ [VIEW] Karte entfernt, neue Größe: " + handKartenBox.getChildren().size());
        } else {
            System.out.println("⚠️ [VIEW] Ungültiger Index: " + index);
        }
    }

    public void clearHand() {
        handKartenBox.getChildren().clear();
        updateKartenAnzahl();
    }

    public void disableCards(boolean disabled) {
        Platform.runLater(() -> {
            System.out.println("🔒 [VIEW] disableCards(" + disabled + ") aufgerufen");
            handKartenBox.setDisable(disabled);

            for (Node card : handKartenBox.getChildren()) {
                card.setDisable(disabled);
                card.setMouseTransparent(disabled);
                card.setOpacity(disabled ? 0.6 : 1.0);
            }
        });
    }

    public void markCardAsSelected(int index) {
        clearCardSelection();

        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            Node selected = handKartenBox.getChildren().get(index);
            if (selected instanceof VBox) {
                VBox card = (VBox) selected;
                card.setStyle(card.getStyle() + " -fx-border-color: #FF6B6B; -fx-border-width: 3;");
                card.setEffect(new Glow(0.3));
            }
        }
    }

    public void clearCardSelection() {
        for (Node node : handKartenBox.getChildren()) {
            if (node instanceof VBox) {
                VBox card = (VBox) node;
                String style = card.getStyle()
                        .replace("-fx-border-color: #FF6B6B;", "")
                        .replace("-fx-border-width: 3;", "-fx-border-width: 2;");
                card.setStyle(style);
                card.setEffect(null);
            }
        }
    }

    public void updateKartenAnzahl() {
        int count = handKartenBox.getChildren().size();
        kartenAnzahlLabel.setText("(" + count + " Karten)");
    }

    public void setKartenAnzahl(int anzahl) {
        kartenAnzahlLabel.setText("(" + anzahl + " Karten)");
    }

    public boolean hatKarten() {
        return !handKartenBox.getChildren().isEmpty();
    }

    public int getKartenAnzahl() {
        return handKartenBox.getChildren().size();
    }

    // ============================================================
    // KARTEN-ERSTELLUNG
    // ============================================================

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

            String tooltipText = cardTooltips.getOrDefault(typ.toLowerCase(), "Karte: " + name);
            Tooltip tooltip = new Tooltip(tooltipText);
            tooltip.setStyle("-fx-font-size: 9px; -fx-background-color: #333; -fx-text-fill: white; -fx-background-radius: 4;");
            Tooltip.install(card, tooltip);

        } else {
            card.setStyle("-fx-background-color: #FFE4B5; -fx-background-radius: 6; -fx-border-color: " + borderColor + "; -fx-border-width: 1.5;");
            card.setPrefWidth(55);
            card.setPrefHeight(70);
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
            Label wertLabel = new Label("⭐" + wert);
            wertLabel.setStyle("-fx-font-size: " + (isHandCard ? "8px" : "6px") +
                    "; -fx-text-fill: #FF6B6B; -fx-font-weight: bold;");
            card.getChildren().add(wertLabel);
        }

        if (isHandCard) {
            card.setStyle(card.getStyle() + " -fx-border-color: " + borderColor + "; -fx-border-width: 2; -fx-border-radius: 8;");
        }

        return card;
    }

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
    // AUSLAGE
    // ============================================================

    public void addCardToAuslage(String spielerName, String cardName, String typ) {
        Platform.runLater(() -> {
            SoundManager.getInstance().play(SoundManager.SoundType.CARD_REVEAL);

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

            Label playerLabel = new Label("👤 " + (spielerName.length() > 10 ? spielerName.substring(0, 8) + "..." : spielerName));
            playerLabel.setStyle("-fx-font-size: 6px; -fx-text-fill: #666; -fx-font-weight: bold;");
            card.getChildren().add(playerLabel);

            auslageBox.getChildren().add(card);
        });
    }

    public void clearAuslage() {
        Platform.runLater(() -> auslageBox.getChildren().clear());
    }

    // ============================================================
    // GEGNER
    // ============================================================

    public void setGegner(List<SpielerDTO> gegnerList, int kartenProSpieler) {
        Platform.runLater(() -> {
            gegnerBox.getChildren().clear();

            if (gegnerList == null || gegnerList.isEmpty()) {
                Label noGegner = new Label("👥 Keine Gegner");
                noGegner.setStyle("-fx-text-fill: #999; -fx-font-size: 12px;");
                gegnerBox.getChildren().add(noGegner);
                return;
            }

            for (SpielerDTO spieler : gegnerList) {
                VBox gegnerCard = new VBox(3);
                gegnerCard.setAlignment(Pos.CENTER);
                gegnerCard.setStyle(
                        "-fx-background-color: white; " +
                                "-fx-background-radius: 8; " +
                                "-fx-padding: 4 8; " +
                                "-fx-border-color: #D2691E; " +
                                "-fx-border-radius: 8; " +
                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 3, 0.1, 0, 1);"
                );
                gegnerCard.setMinWidth(50);
                gegnerCard.setMaxWidth(75);

                Node avatarNode = createAvatarNode(spieler.avatarPath(), spieler.benutzername());
                gegnerCard.getChildren().add(avatarNode);

                Label nameLabel = new Label(spieler.benutzername().length() > 8 ?
                        spieler.benutzername().substring(0, 7) + "..." : spieler.benutzername());
                nameLabel.setStyle("-fx-font-size: 9px; -fx-font-weight: bold; -fx-text-fill: #4A4A4A; -fx-text-alignment: center;");
                gegnerCard.getChildren().add(nameLabel);

                Label cardCount = new Label("🎴 " + kartenProSpieler);
                cardCount.setStyle("-fx-font-size: 8px; -fx-text-fill: #999;");
                gegnerCard.getChildren().add(cardCount);

                Label statusLabel = new Label("🟢 wartet");
                statusLabel.setStyle("-fx-font-size: 7px; -fx-text-fill: #2ECC71;");
                gegnerCard.getChildren().add(statusLabel);

                gegnerBox.getChildren().add(gegnerCard);
            }
        });
    }

    private Node createAvatarNode(String avatarPath, String spielerName) {
        ImageView avatarView = loadAvatar(avatarPath);
        if (avatarView != null) {
            avatarView.setFitWidth(30);
            avatarView.setFitHeight(30);
            avatarView.setPreserveRatio(true);
            Circle clip = new Circle(15, 15, 15);
            avatarView.setClip(clip);
            return avatarView;
        }

        Circle circle = new Circle(15);
        circle.setFill(Color.web("#FFE4B5"));
        circle.setStroke(Color.web("#D2691E"));
        circle.setStrokeWidth(1.5);

        String initials = getInitials(spielerName);
        Text text = new Text(initials);
        text.setFont(Font.font("Poppins", FontWeight.BOLD, 10));
        text.setFill(Color.web("#D2691E"));
        text.setTextAlignment(TextAlignment.CENTER);

        StackPane stack = new StackPane();
        stack.getChildren().addAll(circle, text);
        stack.setPrefSize(30, 30);
        stack.setMaxSize(30, 30);

        Tooltip tooltip = new Tooltip(spielerName);
        Tooltip.install(stack, tooltip);

        return stack;
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.split(" ");
        if (parts.length >= 2) {
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    // ============================================================
    // TIMER
    // ============================================================

    private void startSynchronizedTimer() {
        timerRunning = true;
        timerSeconds = MAX_TIMER;
        updateTimer(timerSeconds);
    }

    public void updateTimerSynchronized(int sekunden) {
        if (sekunden == lastSyncedTimerValue && timerRunning) {
            return;
        }

        lastSyncedTimerValue = sekunden;
        this.timerSeconds = Math.max(0, sekunden);

        Platform.runLater(() -> {
            timerLabel.setText(this.timerSeconds + "s");
            double progress = (double) this.timerSeconds / MAX_TIMER;
            timerProgress.setProgress(progress);

            if (this.timerSeconds <= 5) {
                timerProgress.setStyle("-fx-progress-color: #E74C3C;");
                timerBox.setStyle("-fx-background-color: #FF6B6B; -fx-background-radius: 15; -fx-padding: 2 10;");
                timerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");
            } else if (this.timerSeconds <= 10) {
                timerProgress.setStyle("-fx-progress-color: #F39C12;");
                timerBox.setStyle("-fx-background-color: #FFE066; -fx-background-radius: 15; -fx-padding: 2 10;");
                timerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333;");
            } else {
                timerProgress.setStyle("-fx-progress-color: #2ECC71;");
                timerBox.setStyle("-fx-background-color: #FFE066; -fx-background-radius: 15; -fx-padding: 2 10;");
                timerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333;");
            }

            if (this.timerSeconds <= 0 && timerRunning) {
                timerRunning = false;
                if (controller != null) {
                    controller.onTimerExpired();
                }
            }
        });
    }

    public void updateTimer(int sekunden) {
        updateTimerSynchronized(sekunden);
    }

    public void stopTimer() {
        timerRunning = false;
    }

    public void resetTimer() {
        this.timerSeconds = MAX_TIMER;
        this.lastSyncedTimerValue = -1;
        this.timerRunning = true;

        Platform.runLater(() -> {
            timerLabel.setText(MAX_TIMER + "s");
            timerProgress.setProgress(1.0);
            timerProgress.setStyle("-fx-progress-color: #2ECC71;");
            timerBox.setStyle("-fx-background-color: #FFE066; -fx-background-radius: 15; -fx-padding: 2 10;");
            timerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333;");
            disableCards(false);
        });
    }

    // ============================================================
    // CHAT
    // ============================================================

    public void addChatMessage(String sender, String text, String timestamp) {
        String displayTime;
        if ("Jetzt".equals(timestamp) || timestamp == null || timestamp.isEmpty()) {
            displayTime = "Jetzt";
        } else {
            try {
                LocalDateTime dateTime = LocalDateTime.parse(timestamp);
                displayTime = dateTime.format(CHAT_TIME_FORMATTER);
            } catch (Exception e) {
                displayTime = timestamp;
            }
        }

        String messageText = "[" + displayTime + "] " + sender + ": " + text;
        Label msg = new Label(messageText);
        msg.setStyle("-fx-text-fill: #4A4A4A; -fx-wrap-text: true; -fx-padding: 1; -fx-font-size: 11px;");

        if ("System".equals(sender)) {
            msg.setStyle("-fx-text-fill: #9B9B9B; -fx-font-style: italic; -fx-font-size: 11px;");
        }

        Platform.runLater(() -> {
            chatMessagesBox.getChildren().add(msg);
            chatScrollPane.setVvalue(1.0);
        });
    }

    // ============================================================
    // ANIMATIONEN
    // ============================================================

    public void showPassingAnimation() {
        Platform.runLater(() -> {
            disableCards(true);
            handKartenBox.setStyle("-fx-background-color: rgba(255,228,181,0.4); -fx-background-radius: 10; -fx-padding: 6; -fx-wrap: true;");
        });
    }

    public void hidePassingAnimation() {
        Platform.runLater(() -> {
            disableCards(false);
            handKartenBox.setStyle("-fx-background-color: rgba(255,255,255,0.3); -fx-background-radius: 10; -fx-padding: 6; -fx-wrap: true;");
        });
    }

    // ============================================================
    // 🎉 SPIELENDE - NEU
    // ============================================================

    public void onGameEnd(String gewinner) {
        Platform.runLater(() -> {
            SoundManager.getInstance().play(SoundManager.SoundType.GAME_END);

            // 🎉 Große Anzeige im Chat
            addChatMessage("🏆 SPIEL BEENDET", "🏆 " + gewinner + " hat gewonnen! 🎉", "Jetzt");

            // Alle Karten deaktivieren
            disableCards(true);

            // Timer stoppen
            stopTimer();

            // Musik ändern
            MusicPlayer.getInstance().play(MusicPlayer.MusicType.WIN);

            // 📊 Dialog mit detailliertem Ergebnis
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("🎉 Spiel beendet!");
            alert.setHeaderText("🏆 " + gewinner + " hat gewonnen!");
            alert.setContentText(
                    "Das Spiel ist nach 3 Runden beendet!\n\n" +
                            "🏆 Gewinner: " + gewinner + "\n\n" +
                            "Glückwunsch an den Gewinner! 🎉"
            );

            // 🎨 Dialog stylen
            DialogPane dialogPane = alert.getDialogPane();
            dialogPane.setStyle("-fx-background-color: #FFF8E7;");
            dialogPane.lookupButton(ButtonType.OK).setStyle(
                    "-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20;"
            );

            alert.showAndWait();
        });
    }

    // ============================================================
    // UI-UPDATES
    // ============================================================

    public void updatePunkte(int punkte) {
        Platform.runLater(() -> punkteLabel.setText("🏆 " + punkte));
    }

    public void updateRunde(int runde) {
        Platform.runLater(() -> rundeLabel.setText("Runde " + runde));
    }

    public void updateHandTitle(String text) {
        Platform.runLater(() -> handTitleLabel.setText(text));
    }

    // ============================================================
    // BILDER
    // ============================================================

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

    private ImageView loadAvatar(String avatarPath) {
        if (avatarPath == null || avatarPath.isEmpty()) {
            return null;
        }

        if (iconCache.containsKey(avatarPath)) {
            Image image = iconCache.get(avatarPath);
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(30);
            imageView.setFitHeight(30);
            imageView.setPreserveRatio(true);
            return imageView;
        }

        String[] pathsToTry = {
                avatarPath,
                "/images/Avatars/" + avatarPath.substring(avatarPath.lastIndexOf("/") + 1),
                "/images/Avatars/a1.png",
                "/images/Avatars/bot.png"
        };

        for (String path : pathsToTry) {
            try {
                var url = getClass().getResourceAsStream(path);
                if (url != null) {
                    Image image = new Image(url);
                    iconCache.put(avatarPath, image);
                    ImageView imageView = new ImageView(image);
                    imageView.setFitWidth(30);
                    imageView.setFitHeight(30);
                    imageView.setPreserveRatio(true);
                    return imageView;
                }
            } catch (Exception e) {
                // Continue
            }
        }

        return null;
    }

    // ============================================================
    // HILFSMETHODEN
    // ============================================================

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

    private int getKartenWertFromName(String kartenName) {
        String name = kartenName.toLowerCase();
        if (name.contains("lachs")) return 2;
        if (name.contains("thunfisch")) return 3;
        if (name.contains("ei")) return 1;
        return 0;
    }

    private void resizeCards() {
        if (handKartenBox == null) return;

        int cardCount = handKartenBox.getChildren().size();
        if (cardCount == 0) return;

        double width = stage.getWidth();
        double height = stage.getHeight();

        int maxCardsPerRow = Math.max(6, (int)((width - 250) / 75));
        int rows = (int) Math.ceil((double) cardCount / maxCardsPerRow);

        double cardWidth = Math.min(65, (width - 280) / maxCardsPerRow);
        double cardHeight = Math.min(85, (height - 300) / Math.max(rows, 1));

        cardWidth = Math.max(45, Math.min(75, cardWidth));
        cardHeight = Math.max(60, Math.min(95, cardHeight));

        for (Node node : handKartenBox.getChildren()) {
            if (node instanceof VBox) {
                VBox card = (VBox) node;
                card.setPrefWidth(cardWidth);
                card.setPrefHeight(cardHeight);

                for (Node child : card.getChildren()) {
                    if (child instanceof ImageView) {
                        ImageView img = (ImageView) child;
                        img.setFitWidth(cardWidth * 0.5);
                        img.setFitHeight(cardHeight * 0.45);
                    }
                }
            }
        }

        handKartenBox.setMinHeight(cardHeight + 10);
        handKartenBox.setPrefHeight(cardHeight + 10);
    }

    // ============================================================
    // DIALOGE
    // ============================================================

    public void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Fehler");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ============================================================
    // LEBENSZYKLUS
    // ============================================================

    public void show() {
        stage.show();
    }

    public void close() {
        if (controller != null) {
            controller.stopPolling();
        }
        MusicPlayer.getInstance().stop();
        stage.close();
    }

    public Stage getStage() {
        return stage;
    }
}