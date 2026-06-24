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
 * @version 2.0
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
    private Button addBotButton;
    private Button botTypButton;
    private String selectedBotType = "Einfach";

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

        // ============================================================
        // HEADER - Raum Informationen
        // ============================================================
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

        // ============================================================
        // CENTER - Spielerliste mit Bot-Auswahl
        // ============================================================
        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.CENTER);

        Label spielerTitelLabel = new Label("Spieler im Raum:");
        spielerTitelLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #D2691E;");

        spielerListView = new ListView<>();
        spielerListView.setPrefHeight(300);
        spielerListView.setStyle("-fx-background-color: white; -fx-border-color: #FFE4B5; -fx-border-radius: 10;");

        // ============================================================
        // BOT-AUSWAHL (nur für Host sichtbar)
        // ============================================================
        HBox botControlBox = new HBox(10);
        botControlBox.setAlignment(Pos.CENTER);
        botControlBox.setPadding(new Insets(10, 0, 10, 0));

        // Label für Bot-Bereich
        Label botLabel = new Label("🤖 Bot:");
        botLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #4A4A4A;");

        // ComboBox für Bot-Typ
        ComboBox<String> botTypeCombo = new ComboBox<>();
        botTypeCombo.getItems().addAll("Einfach (zufällig)", "Komplex (strategisch)");
        botTypeCombo.setValue("Einfach (zufällig)");
        botTypeCombo.setStyle("-fx-background-radius: 10; -fx-padding: 4 10;");
        botTypeCombo.setPrefWidth(180);
        botTypeCombo.setOnAction(e -> {
            String selected = botTypeCombo.getValue();
            if (selected != null) {
                if (selected.startsWith("Einfach")) {
                    selectedBotType = "Einfach";
                } else {
                    selectedBotType = "Komplex";
                }
            }
        });

        // Bot hinzufügen Button
        addBotButton = new Button("+ Bot hinzufügen");
        addBotButton.setStyle(
            "-fx-background-color: #9B59B6; -fx-text-fill: white; " +
            "-fx-font-size: 13px; -fx-font-weight: bold; " +
            "-fx-padding: 8 16; -fx-background-radius: 20; -fx-cursor: hand;"
        );
        addBotButton.setOnAction(e -> {
            controller.addBot(selectedBotType);
        });
        addBotButton.setTooltip(new Tooltip("Fügt einen Computergegner zum Raum hinzu"));

        // Bot-Info Label
        Label botInfoLabel = new Label("(max. 5 Spieler gesamt)");
        botInfoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #95A5A6;");

        botControlBox.getChildren().addAll(botLabel, botTypeCombo, addBotButton, botInfoLabel);

        centerBox.getChildren().addAll(spielerTitelLabel, spielerListView, botControlBox);
        root.setCenter(centerBox);

        // ============================================================
        // BOTTOM - Start- und Leave-Buttons
        // ============================================================
        VBox bottomBox = new VBox(15);
        bottomBox.setAlignment(Pos.CENTER);

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        // Start-Button (nur für Host aktiv)
        startButton = new Button("▶ Spiel starten");
        startButton.setStyle(
            "-fx-background-color: #2ECC71; -fx-text-fill: white; " +
            "-fx-font-size: 14px; -fx-font-weight: bold; " +
            "-fx-padding: 10 25; -fx-background-radius: 25; -fx-cursor: hand;"
        );
        startButton.setDisable(true);
        startButton.setOnAction(e -> controller.startGame());
        startButton.setTooltip(new Tooltip("Startet das Spiel (mind. 2 Spieler benötigt)"));

        // Leave-Button
        leaveButton = new Button("🚪 Raum verlassen");
        leaveButton.setStyle(
            "-fx-background-color: #FF6B6B; -fx-text-fill: white; " +
            "-fx-font-size: 14px; -fx-font-weight: bold; " +
            "-fx-padding: 10 20; -fx-background-radius: 25; -fx-cursor: hand;"
        );
        leaveButton.setOnAction(e -> controller.leaveRoom());

        buttonBox.getChildren().addAll(startButton, leaveButton);

        // Status-Label für Bot-Informationen
        Label statusLabel = new Label();
        statusLabel.setId("botStatusLabel");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7F8C8D;");
        statusLabel.setText("💡 Nur der Host kann Bots hinzufügen und das Spiel starten.");

        bottomBox.getChildren().addAll(buttonBox, statusLabel);
        root.setBottom(bottomBox);

        // ============================================================
        // SCENE
        // ============================================================
        Scene scene = new Scene(root, 550, 600);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Warteraum");
        stage.setMinWidth(500);
        stage.setMinHeight(550);
    }

    // ============================================================
    // PUBLIC METHODS (aufgerufen vom Controller)
    // ============================================================

    /**
     * Setzt die Raum-Informationen.
     *
     * @param raumName Der Name des Raums
     * @param currentPlayers Aktuelle Anzahl der Spieler
     * @param maxPlayers Maximale Anzahl der Spieler
     */
    public void setRoomInfo(String raumName, int currentPlayers, int maxPlayers) {
        raumNameLabel.setText("📍 " + raumName);
        spielerCountLabel.setText(currentPlayers + " / " + maxPlayers + " Spieler");
        updateBotButtonState(currentPlayers, maxPlayers);
    }

    /**
     * Setzt detaillierte Raum-Informationen.
     *
     * @param info Zusätzliche Informationen (z.B. Raum-ID)
     */
    public void setRoomDetailedInfo(String info) {
        roomDetailLabel.setText(info);
    }

    /**
     * Aktualisiert die Spielerliste.
     *
     * @param spielerNamen Liste der Spielernamen
     */
    public void updateSpielerListe(List<String> spielerNamen) {
        spielerListView.getItems().clear();
        for (String name : spielerNamen) {
            // Bot-Erkennung: Wenn der Name mit "Bot_" beginnt, Bot-Icon anzeigen
            if (name.startsWith("Bot_") || name.contains("Bot")) {
                spielerListView.getItems().add("🤖 " + name);
            } else {
                spielerListView.getItems().add("👤 " + name);
            }
        }
    }

    /**
     * Aktiviert oder deaktiviert den Start-Button.
     *
     * @param enabled true wenn der Button aktiviert werden soll
     */
    public void setStartButtonEnabled(boolean enabled) {
        startButton.setDisable(!enabled);
    }

    /**
     * Aktualisiert den Zustand des Bot-Buttons.
     *
     * @param currentPlayers Aktuelle Anzahl der Spieler
     * @param maxPlayers Maximale Anzahl der Spieler
     */
    public void updateBotButtonState(int currentPlayers, int maxPlayers) {
        if (addBotButton != null) {
            boolean kannBotHinzugefuegtWerden = currentPlayers < maxPlayers;
            addBotButton.setDisable(!kannBotHinzugefuegtWerden);
            if (!kannBotHinzugefuegtWerden) {
                addBotButton.setStyle(
                    "-fx-background-color: #95A5A6; -fx-text-fill: white; " +
                    "-fx-font-size: 13px; -fx-font-weight: bold; " +
                    "-fx-padding: 8 16; -fx-background-radius: 20; -fx-cursor: default;"
                );
                addBotButton.setTooltip(new Tooltip("Maximale Anzahl an Spielern erreicht"));
            } else {
                addBotButton.setStyle(
                    "-fx-background-color: #9B59B6; -fx-text-fill: white; " +
                    "-fx-font-size: 13px; -fx-font-weight: bold; " +
                    "-fx-padding: 8 16; -fx-background-radius: 20; -fx-cursor: hand;"
                );
                addBotButton.setTooltip(new Tooltip("Fügt einen Computergegner zum Raum hinzu"));
            }
        }
    }

    /**
     * Zeigt eine Informationsmeldung an.
     *
     * @param message Die anzuzeigende Nachricht
     */
    public void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Zeigt eine Fehlermeldung an.
     *
     * @param message Die anzuzeigende Fehlermeldung
     */
    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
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

    // ============================================================
    // GETTER
    // ============================================================

    public Button getAddBotButton() {
        return addBotButton;
    }

    public Button getStartButton() {
        return startButton;
    }

    public Button getLeaveButton() {
        return leaveButton;
    }

    public Stage getStage() {
        return stage;
    }

    public String getSelectedBotType() {
        return selectedBotType;
    }
}
