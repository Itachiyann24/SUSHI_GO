package org.sushi.client.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.sushi.client.controller.LobbyController;
import org.sushi.shared.dto.SpielerDTO;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Die View-Klasse für die Lobby (Hauptansicht nach dem Login).
 *
 * Diese Klasse ist für die Darstellung der grafischen Benutzeroberfläche
 * der Lobby verantwortlich. Sie zeigt:
 * - Die Liste der verfügbaren Spielräume (mit Suchfunktion)
 * - Die Bestenliste (Top 10)
 *
 * @author SEP Gruppe 06
 * @version 2.0
 * @see LobbyController
 * @see SpielerDTO
 */
public class LobbyView {

    private final Stage stage;
    private final LobbyController controller;
    private final SpielerDTO aktuellerSpieler;

    private VBox raeumeContainer;
    private List<VBox> alleRaumKarten = new ArrayList<>();
    private List<String> raumNamen = new ArrayList<>();
    private VBox top10Container;
    private TextField suchFeld;
    private Label spielerLabel;

    public LobbyView(Stage stage, SpielerDTO spieler, LobbyController controller) {
        this.stage = stage;
        this.aktuellerSpieler = spieler;
        this.controller = controller;
        this.controller.setView(this);
        initUI();
        Platform.runLater(() -> controller.onViewReady());
    }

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
        stage.setTitle("Sushi Go! - Lobby");
        stage.setScene(scene);
        stage.show();
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #FFE4B5;");

        // Zurück-Button
        Button backBtn = new Button("← Zurück");
        backBtn.setStyle("-fx-background-color: #D2691E; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
        backBtn.setOnAction(e -> controller.goBack());

        // Titel
        Label titleLabel = new Label("🍣 SUSHI GO! LOBBY");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Spieler-Anzeige
        HBox playerBox = new HBox(10);
        playerBox.setAlignment(Pos.CENTER);
        playerBox.setStyle("-fx-background-color: white; -fx-padding: 5 15; -fx-background-radius: 20;");

        Label playerIcon = new Label("👤");
        playerIcon.setStyle("-fx-font-size: 14px;");

        spielerLabel = new Label(aktuellerSpieler != null ? aktuellerSpieler.benutzername() : "Gast");
        spielerLabel.setStyle("-fx-text-fill: #4A4A4A; -fx-font-size: 14px;");
        playerBox.getChildren().addAll(playerIcon, spielerLabel);

        // Abmelde-Button
        Button logoutBtn = new Button("Abmelden");
        logoutBtn.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> controller.logout());

        header.getChildren().addAll(backBtn, titleLabel, spacer, playerBox, logoutBtn);
        return header;
    }

    private VBox createLeftPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #FFF8E7;");

        // Überschrift
        Label roomsTitle = new Label("📋 VERFÜGBARE RÄUME");
        roomsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Suchfeld
        suchFeld = new TextField();
        suchFeld.setPromptText("Raum suchen...");
        suchFeld.setStyle("-fx-background-radius: 20; -fx-padding: 8 15;");
        suchFeld.textProperty().addListener((observable, oldValue, newValue) -> filterRooms(newValue));

        // Container für Räume
        raeumeContainer = new VBox(10);
        ScrollPane scrollRooms = new ScrollPane(raeumeContainer);
        scrollRooms.setFitToWidth(true);
        scrollRooms.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // Raum erstellen Button
        Button createRoomBtn = new Button("+ Raum erstellen");
        createRoomBtn.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-background-radius: 25; -fx-cursor: hand;");
        createRoomBtn.setOnAction(e -> controller.createRoom());

        panel.getChildren().addAll(roomsTitle, suchFeld, scrollRooms, createRoomBtn);
        return panel;
    }

    private VBox createRightPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #FFF8E7;");

        Label top10Title = new Label("🏆 TOP 10");
        top10Title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        top10Container = new VBox(8);
        ScrollPane scrollTop10 = new ScrollPane(top10Container);
        scrollTop10.setFitToWidth(true);
        scrollTop10.setMaxHeight(400);
        scrollTop10.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        panel.getChildren().addAll(top10Title, scrollTop10);
        return panel;
    }

    /**
     * Filtert die Raum-Liste basierend auf dem Suchtext.
     *
     * @param filter Der Suchtext (Groß-/Kleinschreibung wird ignoriert)
     */
    private void filterRooms(String filter) {
        if (filter == null || filter.isEmpty()) {
            // Zeige alle Räume an
            raeumeContainer.getChildren().clear();
            raeumeContainer.getChildren().addAll(alleRaumKarten);
        } else {
            // Filtere Räume, die den Suchtext enthalten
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

    // ========== ÖFFENTLICHE METHODEN ==========

    public void addRoomCard(String roomName, String host, int currentPlayers, int maxPlayers, String status, boolean hasPassword) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: white; -fx-border-color: #D2691E; -fx-border-radius: 12; -fx-background-radius: 12;");
        card.setPrefWidth(300);

        // Titel
        Label nameLabel = new Label(roomName);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #FF6B6B;");

        // Host-Informationen
        Label infoLabel = new Label("👑 " + host + " | " + currentPlayers + "/" + maxPlayers);
        if (hasPassword) infoLabel.setText(infoLabel.getText() + " 🔒");
        infoLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #4A4A4A;");

        // Status-Anzeige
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

        // Beitreten-Button
        Button joinBtn = new Button("Beitreten");
        if ("voll".equalsIgnoreCase(status) || "im spiel".equalsIgnoreCase(status)) {
            joinBtn.setDisable(true);
            joinBtn.setText("Nicht verfügbar");
            joinBtn.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-background-radius: 20;");
        } else {
            joinBtn.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
            joinBtn.setOnAction(e -> controller.joinRoom(roomName));
        }

        card.getChildren().addAll(nameLabel, infoLabel, statusLabel, joinBtn);

        // Für die Suchfunktion speichern
        raumNamen.add(roomName);
        alleRaumKarten.add(card);
        raeumeContainer.getChildren().add(card);
    }

    public void clearRooms() {
        alleRaumKarten.clear();
        raumNamen.clear();
        raeumeContainer.getChildren().clear();
    }

    public void updateTop10(List<String> rankings) {
        top10Container.getChildren().clear();
        for (String rank : rankings) {
            HBox entry = new HBox(10);
            entry.setAlignment(Pos.CENTER_LEFT);
            entry.setPadding(new Insets(8, 10, 8, 10));
            entry.setStyle("-fx-background-color: white; -fx-border-color: #DEB887; -fx-border-radius: 8;");

            Label rankLabel = new Label(rank);
            rankLabel.setStyle("-fx-text-fill: #4A4A4A; -fx-font-size: 13px;");

            entry.getChildren().add(rankLabel);
            top10Container.getChildren().add(entry);
        }
    }

    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }

    public Stage getStage() {
        return stage;
    }

    public Label getSpielerLabel() {
        return spielerLabel;
    }
}