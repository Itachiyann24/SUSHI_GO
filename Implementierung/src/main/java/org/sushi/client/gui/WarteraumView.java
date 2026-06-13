package org.sushi.client.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.sushi.client.controller.WarteraumController;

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

        // Header
        VBox headerBox = new VBox(5);
        headerBox.setAlignment(Pos.CENTER);

        raumNameLabel = new Label();
        raumNameLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");

        spielerCountLabel = new Label();
        spielerCountLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #4A4A4A;");

        roomDetailLabel = new Label();
        roomDetailLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7F8C8D;");

        headerBox.getChildren().addAll(raumNameLabel, spielerCountLabel, roomDetailLabel);
        root.setTop(headerBox);

        // Center: Spielerliste
        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.CENTER);

        Label spielerTitelLabel = new Label("Spieler im Raum:");
        spielerTitelLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #D2691E;");

        spielerListView = new ListView<>();
        spielerListView.setPrefHeight(400);
        spielerListView.setStyle("-fx-background-color: white; -fx-border-color: #FFE4B5; -fx-border-radius: 10;");

        centerBox.getChildren().addAll(spielerTitelLabel, spielerListView);
        root.setCenter(centerBox);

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

        Scene scene = new Scene(root, 500, 500);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Warteraum");
    }

    public void setRoomInfo(String raumName, int currentPlayers, int maxPlayers) {
        raumNameLabel.setText("📍 " + raumName);
        spielerCountLabel.setText(currentPlayers + " / " + maxPlayers + " Spieler");
    }

    public void setRoomDetailedInfo(String info) {
        roomDetailLabel.setText(info);
    }

    public void updateSpielerListe(List<String> spielerNamen) {
        spielerListView.getItems().clear();
        for (String name : spielerNamen) {
            spielerListView.getItems().add("👤 " + name);
        }
    }

    public void setStartButtonEnabled(boolean enabled) {
        startButton.setDisable(!enabled);
    }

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

    public void show() {
        stage.show();
    }

    public void close() {
        stage.close();
    }
}