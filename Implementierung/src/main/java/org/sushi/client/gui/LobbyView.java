package org.sushi.client.gui;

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
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * Die View-Klasse fuer die Lobby (Hauptansicht nach dem Login).
 * <p>
 * Diese Klasse ist fuer die Darstellung der grafischen Benutzeroberflaeche
 * der Lobby verantwortlich. Sie zeigt:
 * <ul>
 *   <li>Die Liste der verfuegbaren Spielraeume (mit Suchfunktion)</li>
 *   <li>Die Bestenliste (Top 10)</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 2.0
 * @see LobbyController
 * @see SpielerDTO
 */
public class LobbyView {

    /** Das Hauptfenster der Anwendung */
    private final Stage stage;

    /** Der Controller fuer die Geschaeftslogik */
    private final LobbyController controller;

    /** Der aktuell eingeloggte Spieler */
    private final SpielerDTO aktuellerSpieler;

    /** Container fuer die Liste der Spielraeume (links) */
    private VBox raeumeContainer;

    /** Liste aller Raum-Karten (fuer Suchfunktion) */
    private List<VBox> alleRaumKarten = new ArrayList<>();

    /** Liste aller Raumnamen (fuer Suchfunktion) */
    private List<String> raumNamen = new ArrayList<>();

    /** Container fuer die Bestenliste Top 10 (rechts) */
    private VBox top10Container;

    /** Suchfeld fuer die Raum-Suche */
    private TextField suchFeld;

    /** Label zur Anzeige des Spielernamens im Header */
    private Label spielerLabel;

    /** Avatar-ImageView im Header (fuer Aktualisierung) */
    private ImageView headerAvatarImageView;

    /** PlayerBox im Header (fuer Aktualisierung) */
    private HBox playerBox;

    /**
     * Konstruktor fuer die LobbyView.
     *
     * @param stage Das Hauptfenster der Anwendung
     * @param spieler Der eingeloggte Spieler (DTO)
     * @param controller Der zugehoerige Controller
     */
    public LobbyView(Stage stage, SpielerDTO spieler, LobbyController controller) {
        System.out.println("=== LobbyView KONSTRUKTOR ===");
        this.stage = stage;
        this.aktuellerSpieler = spieler;
        this.controller = controller;
        this.controller.setView(this);
        initUI();
        Platform.runLater(() -> controller.onViewReady());
    }

    /**
     * Initialisiert die komplette Benutzeroberflaeche.
     * Erstellt alle Layouts, Container und Steuerelemente.
     */
    private void initUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #FFF8E7;");

        // Kopfbereich (Header)
        HBox header = createHeader();
        header.getStyleClass().add("header");
        mainLayout.setTop(header);

        // Geteilter Bereich (SplitPane) fuer linke und rechte Spalte
        SplitPane centerSplit = new SplitPane();
        centerSplit.setDividerPositions(0.6);

        // Linke Spalte: Verfuegbare Raeume
        VBox leftPanel = createLeftPanel();
        // Rechte Spalte: Top 10
        VBox rightPanel = createRightPanel();

        centerSplit.getItems().addAll(leftPanel, rightPanel);
        mainLayout.setCenter(centerSplit);

        // Szene erstellen und in der bestehenden Stage anzeigen
        Scene scene = new Scene(mainLayout, 1100, 700);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Lobby");
    }

    /**
     * Laedt ein Bild aus dem resources-Ordner.
     *
     * @param path Der Pfad zum Bild (z.B. "/images/Icons/plus.png")
     * @param width Die gewuenschte Breite
     * @param height Die gewuenschte Hoehe
     * @return ImageView oder null bei Fehler
     */
    private ImageView loadIcon(String path, int width, int height) {
        try {
            var url = getClass().getResourceAsStream(path);
            if (url == null) {
                System.err.println("Bild nicht gefunden: " + path);
                return null;
            }
            Image image = new Image(url);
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
     * Laedt ein Avatar-Bild fuer einen Spieler.
     *
     * @param avatarPath Der Pfad zum Avatar
     * @return ImageView oder null bei Fehler
     */
    private ImageView loadAvatar(String avatarPath) {
        if (avatarPath == null || avatarPath.isEmpty()) {
            return null;
        }
        try {
            var url = getClass().getResourceAsStream(avatarPath);
            if (url == null) {
                return null;
            }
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

    /**
     * Laedt den Avatar des aktuellen Spielers.
     *
     * @return ImageView mit dem Avatar oder null
     */
    private ImageView loadPlayerAvatar() {
        if (aktuellerSpieler == null) return null;

        String avatarPath = aktuellerSpieler.avatarPath();
        if (avatarPath == null || avatarPath.isEmpty()) {
            return null;
        }

        try {
            var url = getClass().getResourceAsStream(avatarPath);
            if (url == null) {
                System.err.println("Avatar nicht gefunden: " + avatarPath);
                return null;
            }
            Image image = new Image(url);
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(24);
            imageView.setFitHeight(24);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception e) {
            System.err.println("Fehler beim Laden des Avatars: " + e.getMessage());
            return null;
        }
    }

    /**
     * Erstellt den Kopfbereich (Header) der Lobby.
     * Enthaelt Zurueck-Button, Titel, Spielerinfo und Abmelde-Button.
     *
     * @return Die zusammengebaute HBox fuer den Header
     */
    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #FFE4B5;");

        // Zurueck-Button
        Button backBtn = new Button("← Zurueck");
        backBtn.setStyle("-fx-background-color: #D2691E; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
        backBtn.setOnAction(e -> controller.goBack());

        // Titel mit Sushi-Icon
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        ImageView sushiIcon = loadIcon("/images/Karten/sushi.png", 28, 28);
        if (sushiIcon != null) titleBox.getChildren().add(sushiIcon);

        Label titleLabel = new Label("SUSHI GO! LOBBY");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");
        titleBox.getChildren().add(titleLabel);

        // Platzhalter, um die Elemente nach rechts zu schieben
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Spieler-Anzeige mit Avatar (laedt den gespeicherten Avatar des Spielers)
        playerBox = new HBox(10);
        playerBox.setAlignment(Pos.CENTER);
        playerBox.getStyleClass().add("player-box");
        playerBox.setStyle("-fx-background-color: white; -fx-padding: 5 15; -fx-background-radius: 20;");

        // Avatar des Spielers laden und speichern
        headerAvatarImageView = loadPlayerAvatar();
        if (headerAvatarImageView != null) {
            playerBox.getChildren().add(headerAvatarImageView);
        } else {
            // Fallback: Standard-Avatar
            ImageView defaultAvatar = loadIcon("/images/Avatars/a1.png", 24, 24);
            if (defaultAvatar != null) {
                headerAvatarImageView = defaultAvatar;
                playerBox.getChildren().add(headerAvatarImageView);
            }
        }

        spielerLabel = new Label(aktuellerSpieler != null ? aktuellerSpieler.benutzername() : "Gast");
        spielerLabel.setStyle("-fx-text-fill: #4A4A4A; -fx-font-size: 14px;");
        playerBox.getChildren().add(spielerLabel);

        // Abmelde-Button
        Button logoutBtn = new Button("Abmelden");
        ImageView logoutIcon = loadIcon("/images/Icons/quit.png", 16, 16);
        if (logoutIcon != null) logoutBtn.setGraphic(logoutIcon);
        logoutBtn.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> controller.logout());

        header.getChildren().addAll(backBtn, titleBox, spacer, playerBox, logoutBtn);
        return header;
    }

    /**
     * Erstellt die linke Panel mit der Liste der verfuegbaren Spielraeume.
     * Enthaelt Suchfeld, Raum-Container und Button zum Erstellen eines Raums.
     *
     * @return Die zusammengebaute VBox fuer die linke Spalte
     */
    private VBox createLeftPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #FFF8E7;");

        // Ueberschrift mit Icon
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        ImageView roomIcon = loadIcon("/images/Icons/open-lock.png", 20, 20);
        if (roomIcon != null) titleBox.getChildren().add(roomIcon);

        Label roomsTitle = new Label("VERFUEGBARE RAeUME");
        roomsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        titleBox.getChildren().add(roomsTitle);

        // Suchfeld fuer Raum-Suche
        suchFeld = new TextField();
        suchFeld.setPromptText("Raum suchen...");
        suchFeld.setStyle("-fx-background-radius: 20; -fx-padding: 8 15;");
        suchFeld.textProperty().addListener((observable, oldValue, newValue) -> filterRooms(newValue));

        // Container fuer die Raum-Karten
        raeumeContainer = new VBox(10);

        // Scrollbare Ansicht fuer den Raum-Container
        ScrollPane scrollRooms = new ScrollPane(raeumeContainer);
        scrollRooms.setFitToWidth(true);
        scrollRooms.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // Button zum Erstellen eines neuen Raums
        Button createRoomBtn = new Button("Raum erstellen");
        ImageView plusIcon = loadIcon("/images/Icons/plus.png", 16, 16);
        if (plusIcon != null) createRoomBtn.setGraphic(plusIcon);
        createRoomBtn.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-background-radius: 25; -fx-cursor: hand;");
        createRoomBtn.setOnAction(e -> controller.createRoom());

        panel.getChildren().addAll(titleBox, suchFeld, scrollRooms, createRoomBtn);
        return panel;
    }

    /**
     * Erstellt die rechte Panel mit Top 10 Bestenliste.
     *
     * @return Die zusammengebaute VBox fuer die rechte Spalte
     */
    private VBox createRightPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #FFF8E7;");

        // Top 10 Titel mit Icon
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        ImageView trophyIcon = loadIcon("/images/Icons/admin.png", 20, 20);
        if (trophyIcon != null) titleBox.getChildren().add(trophyIcon);

        Label top10Title = new Label("TOP 10");
        top10Title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        titleBox.getChildren().add(top10Title);

        // Container fuer die Bestenliste
        top10Container = new VBox(8);

        // Scrollbare Ansicht fuer die Bestenliste
        ScrollPane scrollTop10 = new ScrollPane(top10Container);
        scrollTop10.setFitToWidth(true);
        scrollTop10.setMaxHeight(400);
        scrollTop10.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        panel.getChildren().addAll(titleBox, scrollTop10);
        return panel;
    }

    /**
     * Filtert die Raum-Liste basierend auf dem Suchtext.
     *
     * @param filter Der Suchtext (Gross-/Kleinschreibung wird ignoriert)
     */
    private void filterRooms(String filter) {
        if (filter == null || filter.isEmpty()) {
            // Alle Raeume anzeigen
            raeumeContainer.getChildren().clear();
            raeumeContainer.getChildren().addAll(alleRaumKarten);
        } else {
            // Nur Raeume anzeigen, die den Suchtext enthalten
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

    // ========== OEFFENTLICHE METHODEN (aufgerufen vom Controller) ==========

    /**
     * Aktualisiert den Avatar des Spielers im Header.
     *
     * @param avatarPath Der neue Avatar-Pfad
     */
    public void updatePlayerAvatar(String avatarPath) {
        Platform.runLater(() -> {
            if (headerAvatarImageView != null && playerBox != null) {
                // Avatar neu laden
                ImageView newAvatar = loadAvatar(avatarPath);
                if (newAvatar != null) {
                    newAvatar.setFitWidth(24);
                    newAvatar.setFitHeight(24);
                    newAvatar.setPreserveRatio(true);

                    // Avatar im playerBox ersetzen
                    int index = playerBox.getChildren().indexOf(headerAvatarImageView);
                    if (index != -1) {
                        playerBox.getChildren().set(index, newAvatar);
                        headerAvatarImageView = newAvatar;
                    }
                }
            }
        });
    }

    /**
     * Fuegt eine neue Raum-Karte zur Liste der verfuegbaren Raeume hinzu.
     *
     * @param roomName Name des Raums
     * @param host Name des Hosts (Erstellers)
     * @param currentPlayers Aktuelle Anzahl der Spieler im Raum
     * @param maxPlayers Maximale Anzahl der Spieler (2-5)
     * @param status Status des Raums (offen, voll, im spiel)
     * @param hasPassword Ob der Raum passwortgeschuetzt ist
     * @param isHost Ob der aktuelle Spieler der Host ist
     * @param spielerList Liste der Spieler im Raum mit ihren Avataren
     */
    public void addRoomCard(String roomName, String host, int currentPlayers, int maxPlayers,
                            String status, boolean hasPassword, boolean isHost,
                            List<SpielerDTO> spielerList) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: white; -fx-border-color: #D2691E; -fx-border-radius: 12; -fx-background-radius: 12;");
        card.setPrefWidth(300);

        // Titel mit Icon je nach Raumname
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

        // Host-Informationen mit Admin-Icon
        HBox hostBox = new HBox(10);
        hostBox.setAlignment(Pos.CENTER_LEFT);

        ImageView adminIcon = loadIcon("/images/Icons/admin.png", 14, 14);
        if (adminIcon != null) hostBox.getChildren().add(adminIcon);

        Label infoLabel = new Label(host + " | " + currentPlayers + "/" + maxPlayers);
        if (hasPassword) infoLabel.setText(infoLabel.getText() + " (passwortgeschuetzt)");
        infoLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #4A4A4A;");
        hostBox.getChildren().add(infoLabel);
        card.getChildren().add(hostBox);

        // Status-Anzeige
        Label statusLabel = new Label();
        switch (status.toLowerCase()) {
            case "offen":
                statusLabel.setText("Status: Offen");
                statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #2ECC71;");
                break;
            case "voll":
                statusLabel.setText("Status: Voll");
                statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #E74C3C;");
                break;
            case "im spiel":
                statusLabel.setText("Status: Im Spiel");
                statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #F39C12;");
                break;
            default:
                statusLabel.setText("Status: Offen");
                statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #2ECC71;");
        }
        card.getChildren().add(statusLabel);

        // Spielerliste mit Avataren anzeigen
        if (spielerList != null && !spielerList.isEmpty()) {
            HBox spielerBox = new HBox(5);
            spielerBox.setAlignment(Pos.CENTER_LEFT);
            spielerBox.setPadding(new Insets(5, 0, 5, 0));

            Label spielerLabel = new Label("Spieler: ");
            spielerLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #4A4A4A;");
            spielerBox.getChildren().add(spielerLabel);

            for (SpielerDTO spieler : spielerList) {
                // Avatar laden
                ImageView avatar = loadAvatar(spieler.avatarPath());
                if (avatar != null) {
                    avatar.setFitWidth(16);
                    avatar.setFitHeight(16);
                    spielerBox.getChildren().add(avatar);
                } else {
                    Label defaultIcon = new Label("[B]");
                    defaultIcon.setStyle("-fx-font-size: 10px;");
                    spielerBox.getChildren().add(defaultIcon);
                }
            }
            card.getChildren().add(spielerBox);
        }

        // Button-Container fuer Beitreten und Loeschen
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        // Beitreten-Button
        Button joinBtn = new Button("Beitreten");
        if ("voll".equalsIgnoreCase(status) || "im spiel".equalsIgnoreCase(status)) {
            joinBtn.setDisable(true);
            joinBtn.setText("Nicht verfuegbar");
            joinBtn.setStyle("-fx-background-color: #95A5A6; -fx-text-fill: white; -fx-background-radius: 20;");
        } else {
            joinBtn.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
            joinBtn.setOnAction(e -> controller.joinRoom(roomName));
        }
        buttonBox.getChildren().add(joinBtn);

        // Loeschen-Button (nur fuer Host bei offenen Raeumen)
        if (isHost && ("offen".equalsIgnoreCase(status))) {
            Button deleteBtn = new Button("Loeschen");
            deleteBtn.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-background-radius: 20; -fx-cursor: hand;");
            deleteBtn.setOnAction(e -> controller.deleteRoom(roomName));
            buttonBox.getChildren().add(deleteBtn);
        }

        card.getChildren().add(buttonBox);

        // Fuer die Suchfunktion speichern
        raumNamen.add(roomName);
        alleRaumKarten.add(card);
        raeumeContainer.getChildren().add(card);
    }

    /**
     * Loescht alle Raum-Karten aus der Liste.
     */
    public void clearRooms() {
        alleRaumKarten.clear();
        raumNamen.clear();
        raeumeContainer.getChildren().clear();
    }

    /**
     * Aktualisiert die Top 10 Bestenliste.
     *
     * @param rankings Liste der Ranglisten-Eintraege
     */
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

    /**
     * Zeigt eine Fehlermeldung als Dialogfenster an.
     *
     * @param message Die anzuzeigende Fehlermeldung
     */
    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.showAndWait();
    }

    /**
     * Zeigt eine Informationsmeldung als Dialogfenster an.
     *
     * @param message Die anzuzeigende Nachricht
     */
    public void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.showAndWait();
    }

    /**
     * Gibt das Hauptfenster zurueck.
     *
     * @return Das Stage-Objekt
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Gibt das Spieler-Label zurueck.
     *
     * @return Das Label mit dem Spielernamen
     */
    public Label getSpielerLabel() {
        return spielerLabel;
    }
}