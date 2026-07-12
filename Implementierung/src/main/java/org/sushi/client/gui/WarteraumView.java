package org.sushi.client.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.sushi.client.audio.MusicPlayer;
import org.sushi.client.audio.SoundManager;
import org.sushi.client.controller.WarteraumController;

import java.util.List;

/**
 * View-Klasse fuer den Warteraum.
 * <p>
 * Diese Klasse stellt die grafische Benutzeroberflaeche fuer den Warteraum dar,
 * in dem Spieler auf den Spielbeginn warten. Sie enthaelt:
 * <ul>
 *   <li>Anzeige des Raumnamens und der Spieleranzahl</li>
 *   <li>Liste der Spieler im Raum (mit Unterscheidung von Bots)</li>
 *   <li>Bot-Steuerung (Hinzufuegen und Entfernen von Bots)</li>
 *   <li>Button zum Starten des Spiels (nur fuer Host)</li>
 *   <li>Button zum Verlassen des Raums</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see WarteraumController
 * @see MusicPlayer
 * @see SoundManager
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
    private Button removeBotButton;
    private ComboBox<String> botTypeCombo;
    private String selectedBotType = "Einfach";
    private Button audioButton;

    /**
     * Konstruktor fuer die WarteraumView.
     *
     * @param stage Das Hauptfenster der Anwendung
     * @param controller Der zugehoerige WarteraumController
     */
    public WarteraumView(Stage stage, WarteraumController controller) {
        this.stage = stage;
        this.controller = controller;
        this.controller.setView(this);
        initUI();
        MusicPlayer.getInstance().play(MusicPlayer.MusicType.WARTERAUM);
        addAudioControl();
    }

    /**
     * Initialisiert die Benutzeroberflaeche.
     * <p>
     * Erstellt das Hauptlayout mit Header (Rauminformationen),
     * Zentrum (Spielerliste mit Bot-Steuerung) und Footer (Buttons).
     * </p>
     */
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
        spielerListView.setPrefHeight(300);
        spielerListView.setStyle("-fx-background-color: white; -fx-border-color: #FFE4B5; -fx-border-radius: 10;");

        // ContextMenu fuer Rechtsklick auf Bot
        ContextMenu contextMenu = new ContextMenu();
        MenuItem removeBotItem = new MenuItem("Bot entfernen");
        removeBotItem.setOnAction(e -> {
            String selected = spielerListView.getSelectionModel().getSelectedItem();
            if (selected != null && selected.startsWith("[Bot]")) {
                String botName = selected.replace("[Bot] ", "");
                controller.removeBot(botName);
            }
        });
        contextMenu.getItems().add(removeBotItem);
        spielerListView.setContextMenu(contextMenu);

        // Bot-Steuerung
        HBox botControlBox = new HBox(10);
        botControlBox.setAlignment(Pos.CENTER);
        botControlBox.setPadding(new Insets(10, 0, 10, 0));

        Label botLabel = new Label("Bot:");
        botLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #4A4A4A;");

        botTypeCombo = new ComboBox<>();
        botTypeCombo.getItems().addAll("Einfach (zufaellig)", "Komplex (strategisch)");
        botTypeCombo.setValue("Einfach (zufaellig)");
        botTypeCombo.setStyle("-fx-background-radius: 10; -fx-padding: 4 10;");
        botTypeCombo.setPrefWidth(180);
        botTypeCombo.setOnAction(e -> {
            String selected = botTypeCombo.getValue();
            if (selected != null) {
                selectedBotType = selected.startsWith("Einfach") ? "Einfach" : "Komplex";
            }
        });

        addBotButton = new Button("+ Bot hinzufuegen");
        addBotButton.setStyle("-fx-background-color: #9B59B6; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 20; -fx-cursor: hand;");
        addBotButton.setOnAction(e -> controller.addBot(selectedBotType));

        removeBotButton = new Button("- Bot entfernen");
        removeBotButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 20; -fx-cursor: hand;");
        removeBotButton.setOnAction(e -> {
            String selected = spielerListView.getSelectionModel().getSelectedItem();
            if (selected != null && selected.startsWith("[Bot]")) {
                String botName = selected.replace("[Bot] ", "");
                controller.removeBot(botName);
            } else {
                showError("Bitte waehlen Sie einen Bot aus der Liste!");
            }
        });

        Label botInfoLabel = new Label("(max. 5 Spieler gesamt)");
        botInfoLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #95A5A6;");

        botControlBox.getChildren().addAll(botLabel, botTypeCombo, addBotButton, removeBotButton, botInfoLabel);

        centerBox.getChildren().addAll(spielerTitelLabel, spielerListView, botControlBox);
        root.setCenter(centerBox);

        // Bottom: Buttons
        VBox bottomBox = new VBox(15);
        bottomBox.setAlignment(Pos.CENTER);

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        startButton = new Button("Spiel starten");
        startButton.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 25; -fx-cursor: hand;");
        startButton.setDisable(true);
        startButton.setOnAction(e -> controller.startGame());

        leaveButton = new Button("Raum verlassen");
        leaveButton.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 25; -fx-cursor: hand;");
        leaveButton.setOnAction(e -> controller.leaveRoom());

        buttonBox.getChildren().addAll(startButton, leaveButton);
        bottomBox.getChildren().addAll(buttonBox);
        root.setBottom(bottomBox);

        Scene scene = new Scene(root, 600, 600);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Warteraum");
        stage.setMinWidth(550);
        stage.setMinHeight(550);
    }

    /**
     * Fuegt den Audio-Controller zur View hinzu.
     * <p>
     * Erstellt einen Button zum Stummschalten der Musik und Soundeffekte.
     * </p>
     */
    private void addAudioControl() {
        audioButton = new Button("Audio");
        audioButton.setStyle("-fx-background-color: transparent; -fx-font-size: 14px; -fx-cursor: hand; -fx-padding: 5;");
        audioButton.setOnAction(e -> {
            MusicPlayer.getInstance().toggleMute();
            SoundManager.getInstance().toggleMute();
            boolean muted = MusicPlayer.getInstance().isMuted();
            audioButton.setText(muted ? "Stumm" : "Audio");
            if (!muted) {
                SoundManager.getInstance().play(SoundManager.SoundType.BUTTON_CLICK);
            }
        });
        // Audio-Button kann zum Header hinzugefuegt werden
        // headerBox.getChildren().add(audioButton);
    }

    // ========== PUBLIC METHODS ==========

    /**
     * Setzt die Rauminformationen.
     *
     * @param raumName Der Name des Raums
     * @param currentPlayers Die aktuelle Anzahl der Spieler
     * @param maxPlayers Die maximale Anzahl der Spieler
     */
    public void setRoomInfo(String raumName, int currentPlayers, int maxPlayers) {
        raumNameLabel.setText("Raum: " + raumName);
        spielerCountLabel.setText(currentPlayers + " / " + maxPlayers + " Spieler");
        updateBotButtonState(currentPlayers, maxPlayers);
    }

    /**
     * Setzt detaillierte Rauminformationen.
     *
     * @param info Die anzuzeigenden Informationen
     */
    public void setRoomDetailedInfo(String info) {
        roomDetailLabel.setText(info);
    }

    /**
     * Aktualisiert die Spielerliste.
     *
     * @param spielerNamen Die Liste der Spielernamen
     */
    public void updateSpielerListe(List<String> spielerNamen) {
        spielerListView.getItems().clear();
        for (String name : spielerNamen) {
            if (name.startsWith("Bot_") || name.contains("_Bot_")) {
                spielerListView.getItems().add("[Bot] " + name);
            } else {
                spielerListView.getItems().add("[Spieler] " + name);
            }
        }
    }

    /**
     * Aktiviert oder deaktiviert den Start-Button.
     *
     * @param enabled true, wenn der Button aktiviert werden soll
     */
    public void setStartButtonEnabled(boolean enabled) {
        startButton.setDisable(!enabled);
    }

    /**
     * Aktualisiert den Zustand der Bot-Buttons.
     *
     * @param currentPlayers Die aktuelle Anzahl der Spieler
     * @param maxPlayers Die maximale Anzahl der Spieler
     */
    private void updateBotButtonState(int currentPlayers, int maxPlayers) {
        boolean kannBotHinzugefuegtWerden = currentPlayers < maxPlayers;
        addBotButton.setDisable(!kannBotHinzugefuegtWerden);

        if (!kannBotHinzugefuegtWerden) {
            addBotButton.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 20; -fx-cursor: default;");
        } else {
            addBotButton.setStyle("-fx-background-color: #9B59B6; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 20; -fx-cursor: hand;");
        }

        String selected = spielerListView.getSelectionModel().getSelectedItem();
        boolean botAusgewaehlt = selected != null && selected.startsWith("[Bot]");
        removeBotButton.setDisable(!botAusgewaehlt);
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
     * Zeigt die View an und startet die Warteraum-Musik.
     */
    public void show() {
        stage.show();
        MusicPlayer.getInstance().play(MusicPlayer.MusicType.WARTERAUM);
    }

    /**
     * Schliesst die View und stoppt die Musik.
     */
    public void close() {
        MusicPlayer.getInstance().stop();
        stage.close();
    }

    // ========== GETTER ==========

    /**
     * Gibt den Bot-Hinzufuegen-Button zurueck.
     *
     * @return Der Button zum Hinzufuegen eines Bots
     */
    public Button getAddBotButton() { return addBotButton; }

    /**
     * Gibt den Bot-Entfernen-Button zurueck.
     *
     * @return Der Button zum Entfernen eines Bots
     */
    public Button getRemoveBotButton() { return removeBotButton; }

    /**
     * Gibt den Start-Button zurueck.
     *
     * @return Der Button zum Starten des Spiels
     */
    public Button getStartButton() { return startButton; }

    /**
     * Gibt den Verlassen-Button zurueck.
     *
     * @return Der Button zum Verlassen des Raums
     */
    public Button getLeaveButton() { return leaveButton; }

    /**
     * Gibt das Hauptfenster zurueck.
     *
     * @return Das Stage-Objekt
     */
    public Stage getStage() { return stage; }

    /**
     * Gibt die Spielerliste zurueck.
     *
     * @return Die ListView mit den Spielernamen
     */
    public ListView<String> getSpielerListView() { return spielerListView; }

    /**
     * Gibt den ausgewaehlten Bot-Typ zurueck.
     *
     * @return Der Bot-Typ als String
     */
    public String getSelectedBotType() { return selectedBotType; }
}