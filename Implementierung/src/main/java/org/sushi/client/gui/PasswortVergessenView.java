package org.sushi.client.gui;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * View fuer die Passwort-Vergessen-Funktion.
 * <p>
 * Diese Klasse stellt die Benutzeroberflaeche dar, in der der Benutzer
 * seine E-Mail-Adresse eingeben kann, um einen Link zum Zuruecksetzen
 * seines Passworts zu erhalten.
 * </p>
 * <p>
 * Die View enthaelt:
 * <ul>
 *   <li>Ein Textfeld fuer die E-Mail-Adresse</li>
 *   <li>Einen Button zum Senden des Links</li>
 *   <li>Einen Button zur Rueckkehr zum Login</li>
 *   <li>Ein Status-Label fuer Feedback</li>
 * </ul>
 * </p>
 *
 * @author Pascal Nague
 * @version 1.0
 * @see org.sushi.client.controller.PasswortVergessenController
 */
public class PasswortVergessenView {

    private final Stage stage;
    private TextField emailFeld;
    private Button sendenButton;
    private Button zurueckButton;
    private Label statusLabel;
    private Stage parentStage;

    /**
     * Konstruktor fuer die PasswortVergessenView.
     *
     * @param parentStage Die Eltern-Stage (Hauptfenster)
     */
    public PasswortVergessenView(Stage parentStage) {
        this.parentStage = parentStage;
        this.stage = new Stage();
        initUI();
    }

    /**
     * Initialisiert die Benutzeroberflaeche.
     * <p>
     * Erstellt das Hauptlayout, die Karte mit den Eingabefeldern,
     * die Buttons und das dekorative Hintergrundmuster.
     * </p>
     */
    private void initUI() {
        // Hauptlayout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #FFF8E7;");

        // Hintergrundmuster
        Pane backgroundPattern = createBackgroundPattern();
        mainLayout.getChildren().add(backgroundPattern);

        // Zentrale Karte
        VBox cardBox = new VBox(20);
        cardBox.setAlignment(Pos.CENTER);
        cardBox.setPadding(new javafx.geometry.Insets(45, 55, 55, 55));
        cardBox.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 25;"
                        + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 20, 0, 0, 10);"
        );
        cardBox.setMaxWidth(400);

        // Icon (Brief)
        ImageView icon = null;
        try {
            Image image = new Image(getClass().getResourceAsStream("/images/Icons/sushi.png"));
            icon = new ImageView(image);
            icon.setFitHeight(60);
            icon.setFitWidth(60);
        } catch (Exception e) {
            // Fallback: kein Icon
        }

        // Titel
        Label titel = new Label("Passwort vergessen?");
        titel.setFont(Font.font("Poppins", FontWeight.BOLD, 28));
        titel.setTextFill(Color.web("#4A4A4A"));

        // Beschreibung
        Label beschreibung = new Label("Gib deine E-Mail-Adresse ein.\nWir senden dir einen Link zum Zuruecksetzen deines Passworts.");
        beschreibung.setFont(Font.font("Open Sans", 13));
        beschreibung.setTextFill(Color.web("#9B9B9B"));
        beschreibung.setAlignment(Pos.CENTER);
        beschreibung.setWrapText(true);

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #FFE4B5;");
        separator.setMaxWidth(200);

        // E-Mail Feld mit Icon
        HBox emailBox = createEmailField();
        emailFeld = (TextField) emailBox.getChildren().get(1);

        // Senden Button (Rot)
        sendenButton = new Button("Link senden");
        sendenButton.setStyle(
                "-fx-background-color: #FF6B6B;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-family: 'Poppins';"
                        + "-fx-font-size: 14px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 12 30 12 30;"
                        + "-fx-background-radius: 30;"
                        + "-fx-cursor: hand;"
                        + "-fx-effect: dropshadow(gaussian, rgba(255,107,107,0.3), 10, 0, 0, 3);"
        );
        sendenButton.setOnMouseEntered(e
                -> sendenButton.setStyle("-fx-background-color: #FF5252; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 12 30 12 30; -fx-background-radius: 30; -fx-cursor: hand;")
        );
        sendenButton.setOnMouseExited(e
                -> sendenButton.setStyle("-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-family: 'Poppins'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 12 30 12 30; -fx-background-radius: 30; -fx-cursor: hand;")
        );

        // Zurueck Button
        zurueckButton = new Button("← Zurueck zum Login");
        zurueckButton.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-text-fill: #4ECDC4;"
                        + "-fx-font-family: 'Poppins';"
                        + "-fx-font-size: 12px;"
                        + "-fx-padding: 8 15 8 15;"
                        + "-fx-cursor: hand;"
        );
        zurueckButton.setOnMouseEntered(e
                -> zurueckButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #3DBDB4; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-padding: 8 15 8 15; -fx-cursor: hand;")
        );
        zurueckButton.setOnMouseExited(e
                -> zurueckButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #4ECDC4; -fx-font-family: 'Poppins'; -fx-font-size: 12px; -fx-padding: 8 15 8 15; -fx-cursor: hand;")
        );

        // Status Label
        statusLabel = new Label();
        statusLabel.setFont(Font.font("Open Sans", 12));
        statusLabel.setVisible(false);

        // Zusammenbau
        VBox buttonBox = new VBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(sendenButton, zurueckButton);

        VBox contentBox = new VBox(15);
        contentBox.setAlignment(Pos.CENTER);

        if (icon != null) {
            contentBox.getChildren().addAll(icon, titel, beschreibung, separator, emailBox, buttonBox, statusLabel);
        } else {
            contentBox.getChildren().addAll(titel, beschreibung, separator, emailBox, buttonBox, statusLabel);
        }

        cardBox.getChildren().add(contentBox);
        BorderPane.setAlignment(cardBox, Pos.CENTER);
        mainLayout.setCenter(cardBox);

        Scene scene = new Scene(mainLayout, 450, 550);
        stage.setTitle("Sushi Go! - Passwort vergessen");
        stage.setScene(scene);
        stage.setResizable(false);

        // Modal: Verhindert Interaktion mit dem Hauptfenster
        stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
        stage.initOwner(parentStage);
    }

    /**
     * Erstellt das E-Mail-Feld mit einer Ikone.
     *
     * @return Die zusammengebaute HBox mit Icon und Textfeld
     */
    private HBox createEmailField() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle(
                "-fx-background-color: #FFF8E7;"
                        + "-fx-background-radius: 15;"
                        + "-fx-border-color: #FFE4B5;"
                        + "-fx-border-radius: 15;"
                        + "-fx-padding: 0 0 0 15;"
        );
        box.setPrefWidth(280);

        Label iconLabel = new Label("E-Mail");
        iconLabel.setFont(Font.font(16));

        TextField field = new TextField();
        field.setPromptText("E-Mail-Adresse");
        field.setStyle(
                "-fx-background-color: transparent;"
                        + "-fx-font-family: 'Open Sans';"
                        + "-fx-font-size: 14px;"
                        + "-fx-padding: 12 15 12 0;"
        );
        field.setPrefWidth(220);

        box.getChildren().addAll(iconLabel, field);
        return box;
    }

    /**
     * Erstellt das dekorative Hintergrundmuster.
     *
     * @return Die Pane mit den dekorativen Kreisen
     */
    private Pane createBackgroundPattern() {
        Pane pattern = new Pane();
        pattern.setStyle("-fx-background-color: transparent;");
        pattern.setPrefSize(450, 550);

        Circle circle1 = new Circle(50, 50, 80);
        circle1.setFill(Color.web("#FFE4B5"));
        circle1.setOpacity(0.3);

        Circle circle2 = new Circle(400, 500, 100);
        circle2.setFill(Color.web("#FF6B6B"));
        circle2.setOpacity(0.1);

        Circle circle3 = new Circle(380, 100, 40);
        circle3.setFill(Color.web("#4ECDC4"));
        circle3.setOpacity(0.2);

        pattern.getChildren().addAll(circle1, circle2, circle3);
        return pattern;
    }

    // ========== GETTER ==========

    /**
     * Gibt das E-Mail-Eingabefeld zurueck.
     *
     * @return Das TextField fuer die E-Mail
     */
    public TextField getEmailFeld() {
        return emailFeld;
    }

    /**
     * Gibt den Senden-Button zurueck.
     *
     * @return Der Button zum Senden des Links
     */
    public Button getSendenButton() {
        return sendenButton;
    }

    /**
     * Gibt den Zurueck-Button zurueck.
     *
     * @return Der Button zur Rueckkehr zum Login
     */
    public Button getZurueckButton() {
        return zurueckButton;
    }

    // ========== OEFFENTLICHE METHODEN ==========

    /**
     * Setzt die Status-Nachricht in der View.
     *
     * @param nachricht Die anzuzeigende Nachricht
     * @param istFehler Ob es sich um eine Fehlermeldung handelt
     */
    public void setStatusNachricht(String nachricht, boolean istFehler) {
        statusLabel.setText(nachricht);
        statusLabel.setStyle(istFehler
                ? "-fx-text-fill: #E74C3C; -fx-font-family: 'Open Sans'; -fx-font-size: 12px;"
                : "-fx-text-fill: #2ECC71; -fx-font-family: 'Open Sans'; -fx-font-size: 12px;");
        statusLabel.setVisible(true);
    }

    /**
     * Zeigt die View an.
     */
    public void show() {
        stage.show();
    }

    /**
     * Schliesst die View.
     */
    public void close() {
        stage.close();
    }

    /**
     * Leert die Eingabefelder.
     */
    public void clearFields() {
        emailFeld.clear();
    }
}