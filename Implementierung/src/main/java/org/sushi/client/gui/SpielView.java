package org.sushi.client.gui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.sushi.client.controller.SpielController;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielerDTO;

import java.util.HashMap;
import java.util.Map;

/**
 * Die View-Klasse für das Spiel (Spielansicht).
 * Professionelles Kartendesign mit Bildern aus den Ressourcen.
 *
 * @author SEP Gruppe 06
 * @version 3.0
 */
public class SpielView {

    private final Stage stage;
    private final SpielController controller;

    // Header
    private Label rundeLabel;
    private Label punkteLabel;
    private Label timerLabel;
    private HBox timerBox;

    // Kartenspiel
    private HBox handKartenBox;
    private HBox gegnerBox;
    private HBox auslageBox;
    private Label kartenAnzahlLabel;
    private Label handTitleLabel;

    // Chat
    private VBox chatMessagesBox;
    private ScrollPane chatScrollPane;
    private TextField chatInputField;

    private static final Map<String, Image> imageCache = new HashMap<>();
    private static final Map<String, Image> iconCache = new HashMap<>();

    public SpielView(Stage stage, ClientVerbindung verbindung,
                     ClientSession session, SpielerDTO spieler, String raumName) {
        this.stage = stage;
        this.controller = new SpielController();
        this.controller.init(verbindung, session, spieler, raumName);
        this.controller.setView(this);
        initUI();

        stage.setMaximized(true);
        Platform.runLater(this::addTestCards);
    }

    private void initUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #FFF8E7;");

        // Header
        HBox header = createHeader();
        mainLayout.setTop(header);

        // Center
        VBox centerBox = createCenterBox();
        mainLayout.setCenter(centerBox);

        // Chat
        VBox rightPanel = createChatPanel();
        rightPanel.setPrefWidth(220);
        mainLayout.setRight(rightPanel);

        Scene scene = new Scene(mainLayout, 1100, 750);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Spiel");
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
    }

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
            if (iconCache.containsKey(path)) {
                Image image = iconCache.get(path);
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(width);
                imageView.setFitHeight(height);
                imageView.setPreserveRatio(true);
                return imageView;
            }

            var url = getClass().getResourceAsStream(path);
            if (url == null) {
                System.err.println("Icon nicht gefunden: " + path);
                return null;
            }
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
     */
    private Image loadCardImage(String typ) {
        String imageName = typ.toLowerCase() + ".png";
        String path = "/images/Karten/" + imageName;

        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        try {
            var url = getClass().getResourceAsStream(path);
            if (url == null) {
                // Essayer avec la première lettre en majuscule
                String altPath = "/images/Karten/" + typ.substring(0, 1).toUpperCase() + typ.substring(1) + ".png";
                url = getClass().getResourceAsStream(altPath);
                if (url != null) {
                    path = altPath;
                } else {
                    return null;
                }
            }
            Image image = new Image(url, 80, 100, true, true);
            imageCache.put(path, image);
            return image;
        } catch (Exception e) {
            return null;
        }
    }

    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 20, 12, 20));
        header.setStyle("-fx-background-color: #FFEFE6; -fx-border-color: #FF6B6B; -fx-border-width: 3 0 3 0;");

        // ===== BACK BUTTON mit Icon =====
        Button backBtn = new Button();
        backBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 5;");

        ImageView backIcon = loadIcon("/images/Icons/back.png", 28, 28);
        if (backIcon != null) {
            backBtn.setGraphic(backIcon);
        } else {
            backBtn.setText("←");
            backBtn.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #D2691E; -fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 5;");
        }
        backBtn.setOnAction(e -> controller.onLeaveGame());

        // ===== SUSHI LOGO =====
        ImageView sushiIcon = loadIcon("/images/Icons/sushi.png", 24, 24);
        if (sushiIcon != null) {
            sushiIcon.setFitWidth(28);
            sushiIcon.setFitHeight(28);
        }

        // Titel
        HBox titleBox = new HBox(8);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        if (sushiIcon != null) titleBox.getChildren().add(sushiIcon);

        Label titleLabel = new Label("SUSHI GO!");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");
        titleBox.getChildren().add(titleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // ===== TIMER mit Icon =====
        timerBox = new HBox(6);
        timerBox.setAlignment(Pos.CENTER);
        timerBox.setStyle("-fx-background-color: #FFE066; -fx-background-radius: 20; -fx-padding: 4 12;");

        ImageView timerIcon = loadIcon("/images/Icons/timer.png", 18, 18);
        if (timerIcon != null) {
            timerBox.getChildren().add(timerIcon);
        } else {
            Label timerIconLabel = new Label("⏱");
            timerIconLabel.setStyle("-fx-font-size: 14px;");
            timerBox.getChildren().add(timerIconLabel);
        }

        timerLabel = new Label("30s");
        timerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;");
        timerBox.getChildren().add(timerLabel);

        // Runde
        rundeLabel = new Label("Runde 1");
        rundeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #D2691E; -fx-background-color: white; -fx-padding: 4 14; -fx-background-radius: 20;");

        // Punkte
        punkteLabel = new Label("🏆 0");
        punkteLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B; -fx-background-color: white; -fx-padding: 4 14; -fx-background-radius: 20;");

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        // ===== QUIT BUTTON mit Icon =====
        Button leaveBtn = new Button();
        leaveBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 5;");

        ImageView quitIcon = loadIcon("/images/Icons/quit.png", 24, 24);
        if (quitIcon != null) {
            leaveBtn.setGraphic(quitIcon);
        } else {
            leaveBtn.setText("✕");
            leaveBtn.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B; -fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 5;");
        }
        leaveBtn.setOnAction(e -> controller.onLeaveGame());

        header.getChildren().addAll(backBtn, titleBox, spacer, timerBox, rundeLabel, punkteLabel, spacer2, leaveBtn);
        return header;
    }

    private VBox createCenterBox() {
        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.TOP_CENTER);
        centerBox.setPadding(new Insets(15, 20, 20, 20));
        centerBox.setVgrow(centerBox, Priority.ALWAYS);

        // Gegner (oben)
        gegnerBox = new HBox(15);
        gegnerBox.setAlignment(Pos.CENTER);
        gegnerBox.setStyle("-fx-padding: 8; -fx-background-color: rgba(255,244,235,0.5); -fx-background-radius: 12; -fx-border-color: #FFE4B5; -fx-border-radius: 12;");
        gegnerBox.setMinHeight(60);

        Label gegnerLabel = new Label("Gegner werden hier angezeigt");
        gegnerLabel.setStyle("-fx-text-fill: #999; -fx-font-size: 13px;");
        gegnerBox.getChildren().add(gegnerLabel);

        // Auslage (Mitte)
        VBox auslageContainer = new VBox(8);
        auslageContainer.setAlignment(Pos.CENTER);
        auslageContainer.setStyle("-fx-padding: 12; -fx-background-color: rgba(255,244,235,0.5); -fx-background-radius: 12; -fx-border-color: #FFE4B5; -fx-border-radius: 12;");

        Label auslageTitle = new Label("🃏 Ausgespielte Karten");
        auslageTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 13px; -fx-font-weight: bold;");

        auslageBox = new HBox(8);
        auslageBox.setAlignment(Pos.CENTER);
        auslageBox.setMinHeight(50);
        auslageContainer.getChildren().addAll(auslageTitle, auslageBox);

        // Hand (unten)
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

    private VBox createChatPanel() {
        VBox chatPanel = new VBox(8);
        chatPanel.setPadding(new Insets(10));
        chatPanel.setStyle("-fx-background-color: linear-gradient(to bottom, #FFEFE6, #FFE4D0); -fx-border-color: #FF6B6B; -fx-border-width: 0 0 0 2;");

        // Chat Header mit Icon
        HBox chatHeader = new HBox(8);
        chatHeader.setAlignment(Pos.CENTER_LEFT);

        ImageView chatIcon = loadIcon("/images/Icons/chat-bubble.png", 18, 18);
        if (chatIcon != null) {
            chatHeader.getChildren().add(chatIcon);
        }

        Label chatTitle = new Label("Chat");
        chatTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 14px; -fx-font-weight: bold;");
        chatHeader.getChildren().add(chatTitle);

        chatMessagesBox = new VBox(4);
        chatMessagesBox.setPadding(new Insets(8));
        chatMessagesBox.setStyle("-fx-background-color: rgba(255,255,255,0.7); -fx-background-radius: 8;");

        chatScrollPane = new ScrollPane(chatMessagesBox);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setPrefHeight(350);
        chatScrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);

        // Chat Input mit Send Icon
        HBox inputBox = new HBox(5);
        chatInputField = new TextField();
        chatInputField.setPromptText("Nachricht...");
        chatInputField.setStyle("-fx-background-radius: 15; -fx-padding: 6; -fx-background-color: white; -fx-border-color: #FFE4B5; -fx-border-radius: 15;");
        HBox.setHgrow(chatInputField, Priority.ALWAYS);
        chatInputField.setOnAction(e -> controller.onSendMessage(chatInputField.getText()));

        Button sendBtn = new Button();
        sendBtn.setStyle("-fx-background-color: #4ECDC4; -fx-background-radius: 15; -fx-cursor: hand; -fx-padding: 4 8;");

        ImageView sendIcon = loadIcon("/images/Icons/send.png", 16, 16);
        if (sendIcon != null) {
            sendBtn.setGraphic(sendIcon);
        } else {
            sendBtn.setText("📤");
        }
        sendBtn.setOnMouseEntered(e -> sendBtn.setStyle("-fx-background-color: #3DBDB4; -fx-background-radius: 15; -fx-cursor: hand; -fx-padding: 4 8;"));
        sendBtn.setOnMouseExited(e -> sendBtn.setStyle("-fx-background-color: #4ECDC4; -fx-background-radius: 15; -fx-cursor: hand; -fx-padding: 4 8;"));
        sendBtn.setOnAction(e -> controller.onSendMessage(chatInputField.getText()));

        inputBox.getChildren().addAll(chatInputField, sendBtn);

        chatPanel.getChildren().addAll(chatHeader, chatScrollPane, inputBox);
        return chatPanel;
    }

    // ========== CARTES ==========

    private VBox createCardView(String name, String typ, int wert, boolean isHandCard) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(6));

        String borderColor = getCardBorderColor(typ);
        DropShadow shadow = new DropShadow();
        shadow.setRadius(6);
        shadow.setOffsetY(2);
        shadow.setColor(Color.rgb(0, 0, 0, 0.12));

        if (isHandCard) {
            card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-cursor: hand;");
            card.setEffect(shadow);
            card.setPrefWidth(90);
            card.setPrefHeight(130);

            card.setOnMouseEntered(e -> {
                card.setTranslateY(-8);
                card.setScaleX(1.04);
                card.setScaleY(1.04);
                card.setStyle("-fx-background-color: #FFE4B5; -fx-background-radius: 10; -fx-cursor: hand;");
                card.setEffect(new DropShadow(12, Color.rgb(255, 107, 107, 0.3)));
            });
            card.setOnMouseExited(e -> {
                card.setTranslateY(0);
                card.setScaleX(1.0);
                card.setScaleY(1.0);
                card.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-cursor: hand;");
                card.setEffect(shadow);
            });
        } else {
            card.setStyle("-fx-background-color: #FFE4B5; -fx-background-radius: 8;");
            card.setPrefWidth(70);
            card.setPrefHeight(95);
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

        card.setStyle(card.getStyle() + " -fx-border-color: " + borderColor + "; -fx-border-width: 2.5; -fx-border-radius: 10;");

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
            case "stäbchen": return "#3498DB";
            case "teigtasche": return "#E67E22";
            case "dumpling": return "#E67E22";
            default: return "#D2691E";
        }
    }

    // ========== MÉTHODES PUBLIQUES ==========

    public void addCardToHand(String name, String typ, int wert, Runnable onAction) {
        VBox card = createCardView(name, typ, wert, true);
        card.setOnMouseClicked(e -> {
            if (onAction != null) onAction.run();
        });
        handKartenBox.getChildren().add(card);
        updateKartenAnzahl();
    }

    public void addCardToAuslage(String spielerName, String cardName, String typ) {
        VBox card = createCardView(cardName, typ, 0, false);
        Label spielerLabel = new Label(spielerName);
        spielerLabel.setStyle("-fx-font-size: 8px; -fx-text-fill: #666;");
        card.getChildren().add(0, spielerLabel);
        auslageBox.getChildren().add(card);
    }

    public void updateKartenAnzahl() {
        int count = handKartenBox.getChildren().size();
        kartenAnzahlLabel.setText("(" + count + " Karten)");
    }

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

    public void clearHand() {
        handKartenBox.getChildren().clear();
        updateKartenAnzahl();
    }

    public void clearAuslage() {
        auslageBox.getChildren().clear();
    }

    public void markCardAsSelected(int index) {
        for (javafx.scene.Node node : handKartenBox.getChildren()) {
            if (node instanceof VBox) {
                VBox card = (VBox) node;
                String style = card.getStyle();
                style = style.replace("-fx-border-color: #FF6B6B;", "");
                style = style.replace("-fx-border-width: 4;", "-fx-border-width: 2.5;");
                card.setStyle(style);
            }
        }

        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            javafx.scene.Node selected = handKartenBox.getChildren().get(index);
            if (selected instanceof VBox) {
                VBox card = (VBox) selected;
                card.setStyle(card.getStyle() + " -fx-border-color: #FF6B6B; -fx-border-width: 4;");
            }
        }
    }

    public void removeCardFromHand(int index) {
        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            handKartenBox.getChildren().remove(index);
            updateKartenAnzahl();
        }
    }

    public void disableCards(boolean disabled) {
        handKartenBox.setDisable(disabled);
        for (javafx.scene.Node card : handKartenBox.getChildren()) {
            card.setOpacity(disabled ? 0.5 : 1.0);
        }
    }

    public void showConfirmationDialog(String kartenName, Runnable onConfirm) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Karte bestätigen");
        alert.setHeaderText("Möchten Sie diese Karte spielen?");
        alert.setContentText("Gewählte Karte: " + kartenName);
        ButtonType jaButton = new ButtonType("Ja", ButtonBar.ButtonData.YES);
        ButtonType neinButton = new ButtonType("Nein", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(jaButton, neinButton);
        alert.showAndWait().ifPresent(response -> {
            if (response == jaButton && onConfirm != null) onConfirm.run();
        });
    }

    public void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg).showAndWait(); }
    public void showInfo(String msg) { new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); }
    public void updatePunkte(int pts) { punkteLabel.setText("🏆 " + pts); }
    public void updateRunde(int r) { rundeLabel.setText("Runde " + r); }
    public void updateTimer(int s) { timerLabel.setText(s + "s"); }

    public void addChatMessage(String sender, String text, String timestamp) {
        Label msg = new Label("[" + timestamp + "] " + sender + ": " + text);
        msg.setStyle("-fx-text-fill: #4A4A4A; -fx-wrap-text: true; -fx-padding: 2; -fx-font-size: 12px;");
        if (sender.equals("System")) {
            msg.setStyle("-fx-text-fill: #9B9B9B; -fx-font-style: italic; -fx-font-size: 12px;");
        }
        chatMessagesBox.getChildren().add(msg);
        chatScrollPane.setVvalue(1.0);
    }

    public void show() { stage.show(); }
    public void close() { stage.close(); }
    public Stage getStage() { return stage; }

    public void setKartenAnzahl(int anzahl) {
        kartenAnzahlLabel.setText("(" + anzahl + " Karten)");
    }

    public void updateHandTitle(String text) {
        handTitleLabel.setText(text);
    }
}