package org.sushi.client.gui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.sushi.client.controller.LobbyController;
import org.sushi.shared.dto.SpielerDTO;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Die View-Klasse für die Lobby (Hauptansicht nach dem Login).
 *
 * @author SEP Gruppe 06
 * @version 3.2 - Chat avec input en bas
 */
public class LobbyView {

    // ============================================================
    // KONSTANTEN
    // ============================================================

    private static final DateTimeFormatter CHAT_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm");

    // ============================================================
    // FELDER
    // ============================================================

    private final Stage stage;
    private final LobbyController controller;
    private final SpielerDTO aktuellerSpieler;

    private VBox raeumeContainer;
    private List<VBox> alleRaumKarten = new ArrayList<>();
    private List<String> raumNamen = new ArrayList<>();
    private VBox top10Container;
    private TextField suchFeld;
    private Label spielerLabel;
    private ImageView headerAvatarImageView;
    private HBox playerBox;

    // CHAT-BEREICH
    private VBox chatMessagesBox;
    private ScrollPane chatScrollPane;
    private TextField chatInputField;
    private Button chatSendButton;
    private VBox chatContainer;

    // ============================================================
    // KONSTRUKTOR
    // ============================================================

    public LobbyView(Stage stage, SpielerDTO spieler, LobbyController controller) {
        System.out.println("=== LobbyView KONSTRUKTOR ===");
        this.stage = stage;
        this.aktuellerSpieler = spieler;
        this.controller = controller;
        this.controller.setView(this);
        initUI();
        Platform.runLater(() -> controller.onViewReady());
    }

    // ============================================================
    // UI-INITIALISIERUNG
    // ============================================================

    private void initUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #FFF8E7;");

        HBox header = createHeader();
        mainLayout.setTop(header);

        SplitPane centerSplit = new SplitPane();
        centerSplit.setDividerPositions(0.6);

        VBox leftPanel = createLeftPanel();
        VBox rightPanel = createRightPanel();

        centerSplit.getItems().addAll(leftPanel, rightPanel);
        mainLayout.setCenter(centerSplit);

        Scene scene = new Scene(mainLayout, 1100, 700);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Lobby");
    }

    // ============================================================
    // HEADER
    // ============================================================

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #FFE4B5;");

        Button backBtn = new Button("← Zurück");
        backBtn.setStyle("-fx-background-color: #D2691E; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
        backBtn.setOnAction(e -> controller.goBack());

        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        ImageView sushiIcon = loadIcon("/images/Karten/sushi.png", 28, 28);
        if (sushiIcon != null) titleBox.getChildren().add(sushiIcon);

        Label titleLabel = new Label("SUSHI GO! LOBBY");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");
        titleBox.getChildren().add(titleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        playerBox = new HBox(10);
        playerBox.setAlignment(Pos.CENTER);
        playerBox.setStyle("-fx-background-color: white; -fx-padding: 5 15; -fx-background-radius: 20;");

        headerAvatarImageView = loadPlayerAvatar();
        if (headerAvatarImageView != null) {
            playerBox.getChildren().add(headerAvatarImageView);
        } else {
            ImageView defaultAvatar = loadIcon("/images/Avatars/a1.png", 24, 24);
            if (defaultAvatar != null) {
                headerAvatarImageView = defaultAvatar;
                playerBox.getChildren().add(headerAvatarImageView);
            }
        }

        spielerLabel = new Label(aktuellerSpieler != null ? aktuellerSpieler.benutzername() : "Gast");
        spielerLabel.setStyle("-fx-text-fill: #4A4A4A; -fx-font-size: 14px;");
        playerBox.getChildren().add(spielerLabel);

        Button logoutBtn = new Button("Abmelden");
        ImageView logoutIcon = loadIcon("/images/Icons/quit.png", 16, 16);
        if (logoutIcon != null) logoutBtn.setGraphic(logoutIcon);
        logoutBtn.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> controller.logout());

        header.getChildren().addAll(backBtn, titleBox, spacer, playerBox, logoutBtn);
        return header;
    }

    // ============================================================
    // PANEL LINKS
    // ============================================================

    private VBox createLeftPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #FFF8E7;");

        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        ImageView roomIcon = loadIcon("/images/Icons/open-lock.png", 20, 20);
        if (roomIcon != null) titleBox.getChildren().add(roomIcon);

        Label roomsTitle = new Label("VERFÜGBARE RÄUME");
        roomsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        titleBox.getChildren().add(roomsTitle);

        suchFeld = new TextField();
        suchFeld.setPromptText("Raum suchen...");
        suchFeld.setStyle("-fx-background-radius: 20; -fx-padding: 8 15;");
        suchFeld.textProperty().addListener((observable, oldValue, newValue) -> filterRooms(newValue));

        raeumeContainer = new VBox(10);

        ScrollPane scrollRooms = new ScrollPane(raeumeContainer);
        scrollRooms.setFitToWidth(true);
        scrollRooms.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        Button createRoomBtn = new Button("Raum erstellen");
        ImageView plusIcon = loadIcon("/images/Icons/plus.png", 16, 16);
        if (plusIcon != null) createRoomBtn.setGraphic(plusIcon);
        createRoomBtn.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-background-radius: 25; -fx-cursor: hand;");
        createRoomBtn.setOnAction(e -> controller.createRoom());

        panel.getChildren().addAll(titleBox, suchFeld, scrollRooms, createRoomBtn);
        return panel;
    }

    // ============================================================
    // PANEL RECHTS - TOP 10 + CHAT
    // ============================================================

    private VBox createRightPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #FFF8E7;");

        // ============================================================
        // TOP 10
        // ============================================================
        VBox top10Section = new VBox(8);

        HBox top10TitleBox = new HBox(10);
        top10TitleBox.setAlignment(Pos.CENTER_LEFT);

        ImageView trophyIcon = loadIcon("/images/Icons/admin.png", 20, 20);
        if (trophyIcon != null) top10TitleBox.getChildren().add(trophyIcon);

        Label top10Title = new Label("TOP 10");
        top10Title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        top10TitleBox.getChildren().add(top10Title);

        top10Container = new VBox(8);

        ScrollPane scrollTop10 = new ScrollPane(top10Container);
        scrollTop10.setFitToWidth(true);
        scrollTop10.setMaxHeight(250);
        scrollTop10.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: #FFE4B5; -fx-border-radius: 8;");

        top10Section.getChildren().addAll(top10TitleBox, scrollTop10);
        panel.getChildren().add(top10Section);

        // ============================================================
        // CHAT - INPUT EN BAS
        // ============================================================
        Separator chatSeparator = new Separator();
        chatSeparator.setStyle("-fx-background-color: #FFE4B5;");
        panel.getChildren().add(chatSeparator);

        chatContainer = createChatSection();
        VBox.setVgrow(chatContainer, Priority.ALWAYS);
        panel.getChildren().add(chatContainer);

        return panel;
    }

    // ============================================================
    // CHAT - INPUT EN BAS (PIED DE PAGE)
    // ============================================================

    private VBox createChatSection() {
        VBox container = new VBox(0);
        container.setStyle(
                "-fx-background-color: rgba(255,255,255,0.5); " +
                        "-fx-background-radius: 10; " +
                        "-fx-border-color: #FFE4B5; " +
                        "-fx-border-radius: 10; " +
                        "-fx-border-width: 1;"
        );
        VBox.setVgrow(container, Priority.ALWAYS);

        // --- TITRE ---
        HBox chatTitleBox = new HBox(8);
        chatTitleBox.setAlignment(Pos.CENTER_LEFT);
        chatTitleBox.setPadding(new Insets(8, 12, 5, 12));

        ImageView chatIcon = loadIcon("/images/Icons/chat.png", 16, 16);
        if (chatIcon != null) chatTitleBox.getChildren().add(chatIcon);

        Label chatTitleLabel = new Label("💬 Lobby-Chat");
        chatTitleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #D2691E;");
        chatTitleBox.getChildren().add(chatTitleLabel);

        // --- MESSAGES ---
        chatMessagesBox = new VBox(2);
        chatMessagesBox.setPadding(new Insets(5, 10, 5, 10));
        chatMessagesBox.setStyle("-fx-background-color: rgba(255,255,255,0.6); -fx-background-radius: 5;");

        chatScrollPane = new ScrollPane(chatMessagesBox);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border: none;");
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);

        // --- INPUT EN BAS ---
        HBox inputBox = new HBox(6);
        inputBox.setPadding(new Insets(5, 10, 10, 10));
        inputBox.setAlignment(Pos.CENTER);

        chatInputField = new TextField();
        chatInputField.setPromptText("Nachricht schreiben...");
        chatInputField.setStyle(
                "-fx-background-radius: 20; " +
                        "-fx-padding: 8 14; " +
                        "-fx-background-color: white; " +
                        "-fx-border-color: #FFE4B5; " +
                        "-fx-border-radius: 20; " +
                        "-fx-font-size: 12px;"
        );
        HBox.setHgrow(chatInputField, Priority.ALWAYS);

        chatInputField.setOnAction(e -> {
            if (controller != null) {
                controller.sendChatMessage(chatInputField.getText());
            }
            chatInputField.clear();
        });

        chatSendButton = new Button("Senden");
        chatSendButton.setStyle(
                "-fx-background-color: #FF6B6B; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 12px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 8 18; " +
                        "-fx-background-radius: 20; " +
                        "-fx-cursor: hand; " +
                        "-fx-effect: dropshadow(gaussian, rgba(255,107,107,0.3), 6, 0, 0, 2);"
        );
        chatSendButton.setOnMouseEntered(e -> chatSendButton.setStyle(
                "-fx-background-color: #FF5252; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 12px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 8 18; " +
                        "-fx-background-radius: 20; " +
                        "-fx-cursor: hand;"
        ));
        chatSendButton.setOnMouseExited(e -> chatSendButton.setStyle(
                "-fx-background-color: #FF6B6B; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 12px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 8 18; " +
                        "-fx-background-radius: 20; " +
                        "-fx-cursor: hand; " +
                        "-fx-effect: dropshadow(gaussian, rgba(255,107,107,0.3), 6, 0, 0, 2);"
        ));
        chatSendButton.setOnAction(e -> {
            if (controller != null) {
                controller.sendChatMessage(chatInputField.getText());
            }
            chatInputField.clear();
        });

        inputBox.getChildren().addAll(chatInputField, chatSendButton);

        // --- ASSEMBLAGE ---
        container.getChildren().addAll(chatTitleBox, chatScrollPane, inputBox);

        return container;
    }

    // ============================================================
    // 🔥 CHAT-METHODES PUBLIQUES
    // ============================================================

    /**
     * Fügt eine Chat-Nachricht hinzu.
     *
     * @param sender Der Absender
     * @param text Der Nachrichtentext
     */
    public void addChatMessage(String sender, String text) {
        Platform.runLater(() -> {
            String time = LocalDateTime.now().format(CHAT_TIME_FORMATTER);
            String displayText = "[" + time + "] " + sender + ": " + text;

            Label msgLabel = new Label(displayText);
            msgLabel.setStyle("-fx-text-fill: #4A4A4A; -fx-font-size: 11px; -fx-wrap-text: true;");

            if (sender.equals(aktuellerSpieler.benutzername())) {
                msgLabel.setStyle("-fx-text-fill: #FF6B6B; -fx-font-size: 11px; -fx-font-weight: bold; -fx-wrap-text: true;");
            }

            if ("System".equals(sender)) {
                msgLabel.setStyle("-fx-text-fill: #9B9B9B; -fx-font-style: italic; -fx-font-size: 10px; -fx-wrap-text: true;");
            }

            chatMessagesBox.getChildren().add(msgLabel);
            chatScrollPane.setVvalue(1.0);

            if (chatMessagesBox.getChildren().size() > 50) {
                chatMessagesBox.getChildren().remove(0);
            }
        });
    }

    /**
     * Fügt eine System-Nachricht zum Chat hinzu.
     *
     * @param text Der Nachrichtentext
     */
    public void addSystemMessage(String text) {
        addChatMessage("System", text);
    }

    /**
     * Aktualisiert die Anzahl der online Benutzer (optional).
     *
     * @param count Die Anzahl der online Benutzer
     */
    public void updateUserCount(int count) {
        // Diese Methode kann später für eine Anzeige verwendet werden
        // Aktuell wird sie nicht angezeigt
        System.out.println("👥 Online Benutzer: " + count);
    }

    // ============================================================
    // BESTENLISTE
    // ============================================================

    public void updateTop10(List<String> rankings) {
        Platform.runLater(() -> {
            top10Container.getChildren().clear();
            for (String rank : rankings) {
                HBox entry = new HBox(10);
                entry.setAlignment(Pos.CENTER_LEFT);
                entry.setPadding(new Insets(5, 10, 5, 10));
                entry.setStyle("-fx-background-color: white; -fx-border-color: #DEB887; -fx-border-radius: 8;");

                Label rankLabel = new Label(rank);
                rankLabel.setStyle("-fx-text-fill: #4A4A4A; -fx-font-size: 12px;");

                entry.getChildren().add(rankLabel);
                top10Container.getChildren().add(entry);
            }
        });
    }

    // ============================================================
    // RÄUME
    // ============================================================

    public void addRoomCard(String roomName, String host, int currentPlayers, int maxPlayers,
                            String status, boolean hasPassword, boolean isHost,
                            List<SpielerDTO> spielerList) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: white; -fx-border-color: #D2691E; -fx-border-radius: 12; -fx-background-radius: 12;");
        card.setPrefWidth(300);

        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        String iconPath = "/images/Karten/sushi.png";
        if (roomName.contains("Tempura")) iconPath = "/images/Karten/tempura.png";
        if (roomName.contains("Sashimi")) iconPath = "/images/Karten/sashimi.png";
        if (roomName.contains("Beginner")) iconPath = "/images/Karten/nigiri.png";
        if (roomName.contains("Pro")) iconPath = "/images/Karten/maki.png";

        ImageView roomIcon = loadIcon(iconPath, 24, 24);
        if (roomIcon != null) titleBox.getChildren().add(roomIcon);

        Label nameLabel = new Label(roomName);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #FF6B6B;");
        titleBox.getChildren().add(nameLabel);
        card.getChildren().add(titleBox);

        HBox hostBox = new HBox(10);
        hostBox.setAlignment(Pos.CENTER_LEFT);

        ImageView adminIcon = loadIcon("/images/Icons/admin.png", 14, 14);
        if (adminIcon != null) hostBox.getChildren().add(adminIcon);

        Label infoLabel = new Label(host + " | " + currentPlayers + "/" + maxPlayers);
        if (hasPassword) infoLabel.setText(infoLabel.getText() + " 🔒");
        infoLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #4A4A4A;");
        hostBox.getChildren().add(infoLabel);
        card.getChildren().add(hostBox);

        Label statusLabel = new Label();
        switch (status.toLowerCase()) {
            case "offen":
                statusLabel.setText("🟢 Status: Offen");
                statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #2ECC71;");
                break;
            case "voll":
                statusLabel.setText("🔴 Status: Voll");
                statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #E74C3C;");
                break;
            case "im spiel":
                statusLabel.setText("🟡 Status: Im Spiel");
                statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #F39C12;");
                break;
            default:
                statusLabel.setText("🟢 Status: Offen");
                statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #2ECC71;");
        }
        card.getChildren().add(statusLabel);

        if (spielerList != null && !spielerList.isEmpty()) {
            HBox spielerBox = new HBox(5);
            spielerBox.setAlignment(Pos.CENTER_LEFT);
            spielerBox.setPadding(new Insets(5, 0, 5, 0));

            Label spielerLabel = new Label("👥 ");
            spielerLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #4A4A4A;");
            spielerBox.getChildren().add(spielerLabel);

            for (SpielerDTO spieler : spielerList) {
                ImageView avatar = loadAvatar(spieler.avatarPath());
                if (avatar != null) {
                    avatar.setFitWidth(16);
                    avatar.setFitHeight(16);
                    spielerBox.getChildren().add(avatar);
                } else {
                    Label defaultIcon = new Label("👤");
                    defaultIcon.setStyle("-fx-font-size: 12px;");
                    spielerBox.getChildren().add(defaultIcon);
                }
            }
            card.getChildren().add(spielerBox);
        }

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button joinBtn = new Button("Beitreten");
        if ("voll".equalsIgnoreCase(status) || "im spiel".equalsIgnoreCase(status)) {
            joinBtn.setDisable(true);
            joinBtn.setText("Nicht verfügbar");
            joinBtn.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-background-radius: 20;");
        } else {
            joinBtn.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
            joinBtn.setOnAction(e -> controller.joinRoom(roomName));
        }
        buttonBox.getChildren().add(joinBtn);

        if (isHost && ("offen".equalsIgnoreCase(status))) {
            Button deleteBtn = new Button("Löschen");
            deleteBtn.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
            deleteBtn.setOnAction(e -> controller.deleteRoom(roomName));
            buttonBox.getChildren().add(deleteBtn);
        }

        card.getChildren().add(buttonBox);

        raumNamen.add(roomName);
        alleRaumKarten.add(card);
        raeumeContainer.getChildren().add(card);
    }

    public void clearRooms() {
        alleRaumKarten.clear();
        raumNamen.clear();
        raeumeContainer.getChildren().clear();
    }

    private void filterRooms(String filter) {
        if (filter == null || filter.isEmpty()) {
            raeumeContainer.getChildren().clear();
            raeumeContainer.getChildren().addAll(alleRaumKarten);
        } else {
            String lowerFilter = filter.toLowerCase();
            List<VBox> gefilterteRaume = new ArrayList<>();

            for (int i = 0; i < alleRaumKarten.size(); i++) {
                if (raumNamen.get(i).toLowerCase().contains(lowerFilter)) {
                    gefilterteRaume.add(alleRaumKarten.get(i));
                }
            }

            raeumeContainer.getChildren().clear();
            raeumeContainer.getChildren().addAll(gefilterteRaume);
        }
    }

    // ============================================================
    // BILDER
    // ============================================================

    private ImageView loadIcon(String path, int width, int height) {
        try {
            var url = getClass().getResourceAsStream(path);
            if (url == null) return null;
            Image image = new Image(url);
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(width);
            imageView.setFitHeight(height);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception e) {
            return null;
        }
    }

    private ImageView loadAvatar(String avatarPath) {
        if (avatarPath == null || avatarPath.isEmpty()) return null;
        try {
            var url = getClass().getResourceAsStream(avatarPath);
            if (url == null) return null;
            Image image = new Image(url);
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(20);
            imageView.setFitHeight(20);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception e) {
            return null;
        }
    }

    private ImageView loadPlayerAvatar() {
        if (aktuellerSpieler == null) return null;
        String avatarPath = aktuellerSpieler.avatarPath();
        if (avatarPath == null || avatarPath.isEmpty()) return null;
        try {
            var url = getClass().getResourceAsStream(avatarPath);
            if (url == null) return null;
            Image image = new Image(url);
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(24);
            imageView.setFitHeight(24);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception e) {
            return null;
        }
    }

    // ============================================================
    // DIALOGES
    // ============================================================

    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }

    public void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.showAndWait();
    }

    // ============================================================
    // GETTERS
    // ============================================================

    public Stage getStage() {
        return stage;
    }

    public Label getSpielerLabel() {
        return spielerLabel;
    }

    public TextField getChatInputField() {
        return chatInputField;
    }

    public VBox getChatMessagesBox() {
        return chatMessagesBox;
    }

    public ScrollPane getChatScrollPane() {
        return chatScrollPane;
    }

    public Button getChatSendButton() {
        return chatSendButton;
    }
}