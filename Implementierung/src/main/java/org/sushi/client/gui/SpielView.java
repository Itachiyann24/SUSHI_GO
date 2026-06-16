package org.sushi.client.gui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.sushi.client.controller.SpielController;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielerDTO;

/**
 * Die View-Klasse für das Spiel (Spielansicht).
 *
 * Zeigt:
 * - Die eigene Hand
 * - Die ausgespielten Karten
 * - Die Gegner
 * - Chat
 * - Timer und Punkte
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class SpielView {

    /** Das Hauptfenster der Anwendung */
    private final Stage stage;

    /** Der Controller für die Spiel-Logik */
    private final SpielController controller;

    /** Label für die aktuelle Runde */
    private Label rundeLabel;

    /** Label für die Punkteanzeige */
    private Label punkteLabel;

    /** Label für den Timer */
    private Label timerLabel;

    /** Container für den Timer (für Farbwechsel) */
    private HBox timerBox;

    /** Container für die Handkarten des Spielers */
    private HBox handKartenBox;

    /** Container für die Gegner-Anzeige */
    private HBox gegnerBox;

    /** Container für die ausgespielten Karten */
    private HBox auslageBox;

    /** Container für Chat-Nachrichten */
    private VBox chatMessagesBox;

    /** ScrollPane für den Chat */
    private ScrollPane chatScrollPane;

    /** Eingabefeld für Chat-Nachrichten */
    private TextField chatInputField;

    /**
     * Konstruktor für die SpielView.
     *
     * @param stage Das Hauptfenster der Anwendung
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param session Die Client-Session
     * @param spieler Der aktuelle Spieler
     * @param raumName Der Name des Spielraums
     */
    public SpielView(Stage stage, ClientVerbindung verbindung,
                     ClientSession session, SpielerDTO spieler, String raumName) {
        this.stage = stage;
        this.controller = new SpielController();
        this.controller.init(verbindung, session, spieler, raumName);
        this.controller.setView(this);
        initUI();
    }

    /**
     * Initialisiert die komplette Benutzeroberfläche.
     */
    private void initUI() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #FFF8E7;");

        // Kopfbereich (Header)
        HBox header = createHeader();
        mainLayout.setTop(header);

        // Mittelbereich (Center)
        VBox centerBox = createCenterBox();
        mainLayout.setCenter(centerBox);

        // Rechter Bereich (Chat)
        VBox rightPanel = createChatPanel();
        rightPanel.setStyle("-fx-padding: 10; -fx-background-color: linear-gradient(to bottom right, #FFE9D6, #FFD8A8); -fx-border-color: #FF6B6B; -fx-border-width: 0 0 0 4; -fx-border-radius: 10; -fx-background-radius: 10;");
        rightPanel.setPrefWidth(250);
        mainLayout.setRight(rightPanel);

        Scene scene = new Scene(mainLayout, 1200, 800);

        // TEMPORAIRE: Test-Karten anzeigen (nur für Testzwecke)
        Platform.runLater(() -> {
            addTestCards();
        });

        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Spiel");
    }

    /**
     * Fügt Testkarten zur Hand hinzu (nur für visuellen Test)
     */
    private void addTestCards() {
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
     * Erstellt den Kopfbereich (Header) der Spielansicht.
     *
     * @return Die zusammengebaute HBox für den Header
     */
    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setStyle("-fx-background-color: #FFEFE6; -fx-border-color: #FF6B6B; -fx-border-width: 4 0 4 0; -fx-background-radius: 8;");

        // Titel mit Sushi-Icon
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("🍣 SUSHI GO! - SPIEL");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");
        titleBox.getChildren().add(titleLabel);

        // Platzhalter für flexible Anordnung
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Timer-Box
        timerBox = new HBox(8);
        timerBox.setAlignment(Pos.CENTER);
        timerBox.setStyle("-fx-background-color: #FFE066; -fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 6 14; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 8, 0.2, 0, 2);");

        Label timerIcon = new Label("⏱️");
        timerIcon.setStyle("-fx-font-size: 16px;");

        timerLabel = new Label("30s");
        timerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333333;");

        timerBox.getChildren().addAll(timerIcon, timerLabel);

        // Runden-Anzeige
        rundeLabel = new Label("Runde 1");
        rundeLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #D2691E; -fx-background-color: white; -fx-padding: 5 15; -fx-background-radius: 20;");

        // Punkte-Anzeige
        punkteLabel = new Label("🏆 0 Punkte");
        punkteLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B; -fx-background-color: white; -fx-padding: 5 15; -fx-background-radius: 20;");

        // Verlassen-Button
        Button leaveBtn = new Button("Verlassen");
        leaveBtn.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-cursor: hand; -fx-padding: 8 16;");
        leaveBtn.setOnMouseEntered(e -> leaveBtn.setStyle("-fx-background-color: #FF5252; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-cursor: hand; -fx-padding: 8 16;"));
        leaveBtn.setOnMouseExited(e -> leaveBtn.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-cursor: hand; -fx-padding: 8 16;"));
        leaveBtn.setOnAction(e -> controller.onLeaveGame());

        header.getChildren().addAll(titleBox, spacer, timerBox, rundeLabel, punkteLabel, leaveBtn);
        return header;
    }

    /**
     * Erstellt den Mittelbereich mit Gegnern, Auslage und Handkarten.
     *
     * @return Die zusammengebaute VBox für den Mittelbereich
     */
    private VBox createCenterBox() {
        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.TOP_CENTER);
        centerBox.setPadding(new Insets(20));

        // Gegner-Bereich (oben)
        gegnerBox = new HBox(20);
        gegnerBox.setAlignment(Pos.CENTER);
        gegnerBox.setStyle("-fx-padding: 10; -fx-background-color: #FFF8E7; -fx-background-radius: 15; -fx-border-color: #FFE4B5; -fx-border-radius: 15;");

        Label gegnerLabel = new Label("Gegner werden hier angezeigt");
        gegnerLabel.setStyle("-fx-text-fill: #4A4A4A; -fx-font-size: 14px;");
        gegnerBox.getChildren().add(gegnerLabel);

        // Auslage-Bereich (Mitte)
        VBox auslageBoxContainer = new VBox(10);
        auslageBoxContainer.setAlignment(Pos.CENTER);
        auslageBoxContainer.setStyle("-fx-padding: 20; -fx-background-color: #FFF8E7; -fx-background-radius: 15; -fx-border-color: #FFE4B5; -fx-border-radius: 15;");

        Label auslageTitle = new Label("🃏 Ausgespielte Karten");
        auslageTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 14px; -fx-font-weight: bold;");

        auslageBox = new HBox(10);
        auslageBox.setAlignment(Pos.CENTER);
        auslageBoxContainer.getChildren().addAll(auslageTitle, auslageBox);

        // Handkarten-Bereich (unten)
        VBox handBoxContainer = new VBox(10);
        handBoxContainer.setAlignment(Pos.CENTER);
        handBoxContainer.setStyle("-fx-padding: 20; -fx-background-color: #FFF8E7; -fx-background-radius: 15; -fx-border-color: #FFE4B5; -fx-border-radius: 15;");

        Label handTitle = new Label("🎴 Deine Hand");
        handTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 14px; -fx-font-weight: bold;");

        handKartenBox = new HBox(10);
        handKartenBox.setAlignment(Pos.CENTER);
        handBoxContainer.getChildren().addAll(handTitle, handKartenBox);

        centerBox.getChildren().addAll(gegnerBox, auslageBoxContainer, handBoxContainer);
        return centerBox;
    }

    /**
     * Erstellt den Chat-Bereich auf der rechten Seite.
     *
     * @return Die zusammengebaute VBox für den Chat
     */
    private VBox createChatPanel() {
        VBox chatPanel = new VBox(10);
        chatPanel.setPadding(new Insets(10));

        Label chatTitle = new Label("💬 Chat");
        chatTitle.setStyle("-fx-text-fill: #D2691E; -fx-font-size: 16px; -fx-font-weight: bold;");

        chatMessagesBox = new VBox(5);
        chatMessagesBox.setPadding(new Insets(10));
        chatMessagesBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #FFE4B5; -fx-border-radius: 10;");

        chatScrollPane = new ScrollPane(chatMessagesBox);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setPrefHeight(400);
        chatScrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        HBox inputBox = new HBox(5);
        chatInputField = new TextField();
        chatInputField.setPromptText("Nachricht senden...");
        chatInputField.setStyle("-fx-background-radius: 15; -fx-padding: 8; -fx-background-color: white; -fx-border-color: #FFE4B5; -fx-border-radius: 15;");
        HBox.setHgrow(chatInputField, Priority.ALWAYS);
        chatInputField.setOnAction(e -> controller.onSendMessage(chatInputField.getText()));

        Button sendBtn = new Button("📤");
        sendBtn.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15; -fx-cursor: hand; -fx-padding: 8 12; -fx-font-size: 14px;");
        sendBtn.setOnMouseEntered(e -> sendBtn.setStyle("-fx-background-color: #3DBDB4; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15; -fx-cursor: hand; -fx-padding: 8 12; -fx-font-size: 14px;"));
        sendBtn.setOnMouseExited(e -> sendBtn.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15; -fx-cursor: hand; -fx-padding: 8 12; -fx-font-size: 14px;"));
        sendBtn.setOnAction(e -> controller.onSendMessage(chatInputField.getText()));

        inputBox.getChildren().addAll(chatInputField, sendBtn);

        chatPanel.getChildren().addAll(chatTitle, chatScrollPane, inputBox);
        return chatPanel;
    }

    // ========== METHODEN FÜR KARTEN ==========

    /**
     * Fügt eine Karte zur Hand des Spielers hinzu.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp (für die Farbe)
     * @param wert Der Punktwert der Karte
     * @param onAction Die Aktion beim Klick auf die Karte
     */
    public void addCardToHand(String name, String typ, int wert, Runnable onAction) {
        VBox card = createCardView(name, typ, wert, true);
        card.setOnMouseClicked(e -> {
            if (onAction != null) {
                onAction.run();
            }
        });
        handKartenBox.getChildren().add(card);
    }

    /**
     * Fügt eine Karte zur Auslage hinzu.
     *
     * @param spielerName Der Name des Spielers, der die Karte gespielt hat
     * @param cardName Der Name der Karte
     * @param typ Der Kartentyp
     */
    public void addCardToAuslage(String spielerName, String cardName, String typ) {
        VBox card = createAuslageCard(spielerName, cardName, typ);
        auslageBox.getChildren().add(card);
    }

    /**
     * Erstellt eine visuelle Kartenansicht.
     *
     * @param name Der Name der Karte
     * @param typ Der Kartentyp
     * @param wert Der Punktwert
     * @param isHandCard true für Handkarte, false für Auslagekarte
     * @return Die erstellte Karten-View
     */
    private VBox createCardView(String name, String typ, int wert, boolean isHandCard) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));

        String borderColor = getCardBorderColor(typ);

        if (isHandCard) {
            card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: " + borderColor + "; -fx-border-radius: 12; -fx-border-width: 3; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 5, 0.1, 0, 2);");
            card.setMinWidth(100);
            card.setMinHeight(130);

            // Hover-Effekt für Handkarten
            card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #FFE4B5; -fx-background-radius: 12; -fx-border-color: " + borderColor + "; -fx-border-radius: 12; -fx-border-width: 3; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0.2, 0, 3);"));
            card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-color: " + borderColor + "; -fx-border-radius: 12; -fx-border-width: 3; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 5, 0.1, 0, 2);"));
        } else {
            card.setStyle("-fx-background-color: #FFE4B5; -fx-background-radius: 10; -fx-border-color: " + borderColor + "; -fx-border-radius: 10; -fx-border-width: 2;");
            card.setMinWidth(80);
            card.setMinHeight(100);
        }

        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: " + (isHandCard ? "12px" : "11px") + "; -fx-font-weight: bold; -fx-text-fill: #4A4A4A;");

        Label wertLabel = new Label(wert > 0 ? "⭐ " + wert + " Pkt" : "");
        wertLabel.setStyle("-fx-font-size: " + (isHandCard ? "12px" : "10px") + "; -fx-text-fill: #FF6B6B;");

        card.getChildren().addAll(nameLabel, wertLabel);
        return card;
    }

    /**
     * Erstellt eine Auslage-Kartenansicht mit Spielername.
     *
     * @param spielerName Der Name des Spielers
     * @param cardName Der Name der Karte
     * @param typ Der Kartentyp
     * @return Die erstellte Auslage-Karte
     */
    private VBox createAuslageCard(String spielerName, String cardName, String typ) {
        VBox card = new VBox(3);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(5));

        String borderColor = getCardBorderColor(typ);
        card.setStyle("-fx-background-color: #FFE4B5; -fx-background-radius: 10; -fx-border-color: " + borderColor + "; -fx-border-radius: 10; -fx-border-width: 2;");
        card.setMinWidth(80);
        card.setMinHeight(100);

        Label spielerLabel = new Label("👤 " + spielerName);
        spielerLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #666;");

        Label nameLabel = new Label(cardName);
        nameLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #4A4A4A;");

        card.getChildren().addAll(spielerLabel, nameLabel);
        return card;
    }

    /**
     * Gibt die Border-Farbe basierend auf dem Kartentyp zurück.
     *
     * @param typ Der Kartentyp
     * @return Die Hex-Farbe als String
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

    /**
     * Setzt die Anzeige der Gegner.
     *
     * @param gegnerNamen Liste der Gegnernamen
     */
    public void setGegner(java.util.List<String> gegnerNamen) {
        gegnerBox.getChildren().clear();
        for (String name : gegnerNamen) {
            VBox gegnerCard = new VBox(5);
            gegnerCard.setAlignment(Pos.CENTER);
            gegnerCard.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #D2691E; -fx-border-radius: 10; -fx-padding: 8; -fx-min-width: 80; -fx-min-height: 100;");

            Label nameLabel = new Label(name);
            nameLabel.setStyle("-fx-text-fill: #4A4A4A; -fx-font-size: 12px; -fx-font-weight: bold;");

            Label cardBack = new Label("🎴");
            cardBack.setStyle("-fx-font-size: 40px; -fx-alignment: center;");

            gegnerCard.getChildren().addAll(nameLabel, cardBack);
            gegnerBox.getChildren().add(gegnerCard);
        }
    }

    /**
     * Leert die Hand des Spielers.
     */
    public void clearHand() {
        handKartenBox.getChildren().clear();
    }

    /**
     * Leert die Auslage.
     */
    public void clearAuslage() {
        auslageBox.getChildren().clear();
    }

    // ========== NEUE METHODEN FÜR KARTENINTERAKTION ==========

    /**
     * Markiert eine Karte als ausgewählt.
     *
     * @param index Der Index der Karte in der Hand
     */
    public void markCardAsSelected(int index) {
        // Entferne vorherige Markierungen
        for (javafx.scene.Node node : handKartenBox.getChildren()) {
            String style = node.getStyle();
            style = style.replace("-fx-border-width: 4;", "-fx-border-width: 3;");
            style = style.replace("-fx-border-color: #FF6B6B;", "");
            node.setStyle(style);
        }

        // Markiere die ausgewählte Karte
        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            javafx.scene.Node selectedCard = handKartenBox.getChildren().get(index);
            String currentStyle = selectedCard.getStyle();
            selectedCard.setStyle(currentStyle + " -fx-border-color: #FF6B6B; -fx-border-width: 4;");
        }
    }

    /**
     * Entfernt eine Karte aus der Hand.
     *
     * @param index Der Index der zu entfernenden Karte
     */
    public void removeCardFromHand(int index) {
        if (index >= 0 && index < handKartenBox.getChildren().size()) {
            handKartenBox.getChildren().remove(index);
        }
    }

    /**
     * Aktiviert oder deaktiviert die Karten (während des Wartens).
     *
     * @param disabled true = Karten können nicht angeklickt werden
     */
    public void disableCards(boolean disabled) {
        for (javafx.scene.Node card : handKartenBox.getChildren()) {
            card.setDisable(disabled);
            if (disabled) {
                card.setOpacity(0.5);
            } else {
                card.setOpacity(1.0);
            }
        }
    }

    /**
     * Zeigt einen Bestätigungsdialog für die Kartenauswahl an.
     *
     * @param kartenName Der Name der gewählten Karte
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

    // ========== METHODEN ZUM AKTUALISIEREN DER ANZEIGE ==========

    /**
     * Aktualisiert die Punkteanzeige.
     *
     * @param punkte Die neuen Punkte
     */
    public void updatePunkte(int punkte) {
        punkteLabel.setText("🏆 " + punkte + " Punkte");
    }

    /**
     * Aktualisiert die Rundenanzeige.
     *
     * @param runde Die aktuelle Runde (1-3)
     */
    public void updateRunde(int runde) {
        rundeLabel.setText("Runde " + runde);
    }

    /**
     * Aktualisiert den Timer.
     *
     * @param sekunden Verbleibende Sekunden
     */
    public void updateTimer(int sekunden) {
        timerLabel.setText(sekunden + "s");
        if (sekunden <= 5) {
            timerBox.setStyle("-fx-background-color: #FF6B6B; -fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 6 14; -fx-effect: dropshadow(gaussian, rgba(255,107,107,0.5), 8, 0.3, 0, 0);");
            timerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        } else {
            timerBox.setStyle("-fx-background-color: #FFE066; -fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 6 14; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 8, 0.2, 0, 2);");
            timerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        }
    }

    /**
     * Setzt den Spielstatus (ob der Spieler am Zug ist).
     *
     * @param isMyTurn true wenn der Spieler am Zug ist
     */
    public void setTurn(boolean isMyTurn) {
        if (isMyTurn) {
            timerBox.setStyle("-fx-background-color: #2ECC71; -fx-background-radius: 20; -fx-border-radius: 20; -fx-padding: 6 14; -fx-effect: dropshadow(gaussian, rgba(46,204,113,0.5), 8, 0.3, 0, 0);");
            timerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        }
    }

    /**
     * Fügt eine Chat-Nachricht hinzu.
     *
     * @param sender Der Absender der Nachricht
     * @param text Der Nachrichtentext
     * @param timestamp Der Zeitstempel der Nachricht
     */
    public void addChatMessage(String sender, String text, String timestamp) {
        Label msg = new Label("[" + timestamp + "] " + sender + ": " + text);
        msg.setStyle("-fx-text-fill: #4A4A4A; -fx-wrap-text: true; -fx-padding: 2;");
        if (sender.equals("System")) {
            msg.setStyle("-fx-text-fill: #9B9B9B; -fx-font-style: italic; -fx-padding: 2;");
        }
        chatMessagesBox.getChildren().add(msg);
        chatScrollPane.setVvalue(1.0);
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

    /**
     * Gibt das Hauptfenster zurück.
     *
     * @return Das Stage-Objekt
     */
    public Stage getStage() {
        return stage;
    }
}