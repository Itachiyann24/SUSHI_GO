package org.sushi.client.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.sushi.client.controller.WarteraumController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * View für den Warteraum (Spielraum-Warteschlange).
 * Zeigt die Spieler im Raum an, bevor das Spiel startet.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class WarteraumView {

    private final Stage stage;
    private final WarteraumController controller;
    private ListView<String> spielerListView;
    private Label raumNameLabel;
    private Label spielerCountLabel;
    private Label roomDetailLabel;
    private Button startButton;
    private Button leaveButton;
    private VBox chatMessagesBox;
    private ScrollPane chatScrollPane;
    private TextField chatInputField;
    private Button chatSendButton;

    public WarteraumView(Stage stage, WarteraumController controller) {
        this.stage = stage;
        this.controller = controller;
        this.controller.setView(this);
        initUI();
    }

    private void initUI() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #FFF8E7;");
        root.setPadding(new Insets(20));

        // Header mit Raumname
        VBox headerBox = new VBox(5);
        headerBox.setAlignment(Pos.CENTER);

        raumNameLabel = new Label();
        raumNameLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");

        spielerCountLabel = new Label();
        spielerCountLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #4A4A4A;");

        roomDetailLabel = new Label();
        roomDetailLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7F8C8D; -fx-font-family: 'Courier New';");

        headerBox.getChildren().addAll(raumNameLabel, spielerCountLabel, roomDetailLabel);
        root.setTop(headerBox);

        // Content Area (Center)
        HBox contentBox = new HBox(20);
        contentBox.setAlignment(Pos.CENTER);
        VBox.setVgrow(contentBox, Priority.ALWAYS);

        // Left side: Spielerliste
        VBox leftBox = new VBox(15);
        leftBox.setAlignment(Pos.TOP_CENTER);
        leftBox.setPrefWidth(250);

        Label spielerTitelLabel = new Label("Spieler im Raum:");
        spielerTitelLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #D2691E;");

        spielerListView = new ListView<>();
        spielerListView.setPrefHeight(300);
        spielerListView.setStyle("-fx-background-color: white; -fx-border-color: #FFE4B5; -fx-border-radius: 10;");

        leftBox.getChildren().addAll(spielerTitelLabel, spielerListView);

        // Right side: Chat
        VBox chatBox = new VBox(10);
        chatBox.setAlignment(Pos.TOP_CENTER);
        chatBox.setPrefWidth(350);
        HBox.setHgrow(chatBox, Priority.ALWAYS);

        Label chatTitelLabel = new Label("Sushis Chat:");
        chatTitelLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #D2691E;");

        chatMessagesBox = new VBox(5);
        chatMessagesBox.setPadding(new Insets(10));
        chatMessagesBox.setStyle("-fx-background-color: white;");

        chatScrollPane = new ScrollPane(chatMessagesBox);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setPrefHeight(250);
        chatScrollPane.setStyle("-fx-background-color: white; -fx-border-color: #FFE4B5; -fx-border-radius: 10;");
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);

        HBox chatInputBox = new HBox(5);
        chatInputField = new TextField();
        chatInputField.setPromptText("Nachricht eingeben...");
        chatInputField.setStyle("-fx-background-radius: 15; -fx-padding: 5 10;");
        HBox.setHgrow(chatInputField, Priority.ALWAYS);
        chatInputField.setOnAction(e -> sendChatMessage());

        chatSendButton = new Button("Senden");
        chatSendButton.setStyle("-fx-background-color: #3498DB; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15; -fx-cursor: hand;");
        chatSendButton.setOnAction(e -> sendChatMessage());

        chatInputBox.getChildren().addAll(chatInputField, chatSendButton);
        chatBox.getChildren().addAll(chatTitelLabel, chatScrollPane, chatInputBox);

        contentBox.getChildren().addAll(leftBox, chatBox);
        root.setCenter(contentBox);

        // Bottom: Buttons
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20, 0, 0, 0));

        startButton = new Button("Spiel starten");
        startButton.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 25; -fx-cursor: hand;");
        startButton.setDisable(true);
        startButton.setOnAction(e -> controller.startGame());

        leaveButton = new Button("Raum verlassen");
        leaveButton.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 25; -fx-cursor: hand;");
        leaveButton.setOnAction(e -> controller.leaveRoom());

        buttonBox.getChildren().addAll(startButton, leaveButton);
        root.setBottom(buttonBox);

        Scene scene = new Scene(root, 700, 550);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Warteraum");
    }

    private void sendChatMessage() {
        String text = chatInputField.getText();
        if (text != null && !text.trim().isEmpty()) {
            controller.sendChatMessage(text);
            chatInputField.clear();
        }
    }

    public void addChatMessage(String sender, String text, String timestamp) {
        Label label = new Label("[" + timestamp + "] " + sender + ": " + text);
        label.setWrapText(true);
        if (sender.equals("System")) {
            label.setStyle("-fx-text-fill: #7F8C8D; -fx-font-style: italic;");
        } else {
            label.setStyle("-fx-text-fill: #2C3E50;");
        }
        chatMessagesBox.getChildren().add(label);
        // Scroll to bottom
        chatScrollPane.setVvalue(1.0);
    }


    public void setRoomInfo(String raumName, int currentPlayers, int maxPlayers) {
        raumNameLabel.setText("📍 " + raumName);
        spielerCountLabel.setText(currentPlayers + " / " + maxPlayers + " Spieler");
    }

    public void setRoomDetailedInfo(String info) {
        roomDetailLabel.setText(info);
    }

    /**
     * Aktualisiert die Liste der Spieler im Raum.
     *
     * @param spielerNamen Liste der Spielernamen
     */
    public void updateSpielerListe(List<String> spielerNamen) {
        spielerListView.getItems().clear();
        for (String name : spielerNamen) {
            spielerListView.getItems().add("👤 " + name);
        }
    }

    /**
     * Aktiviert oder deaktiviert den Start-Button.
     *
     * @param enabled true = Button aktiv, false = Button deaktiviert
     */
    public void setStartButtonEnabled(boolean enabled) {
        startButton.setDisable(!enabled);
    }

    /**
     * Zeigt eine Informationsmeldung als Dialog an.
     *
     * @param message Die anzuzeigende Nachricht
     */
    public void showInfo(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Zeigt eine Fehlermeldung als Dialog an.
     *
     * @param message Die anzuzeigende Fehlermeldung
     */
    public void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Fehler");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
}