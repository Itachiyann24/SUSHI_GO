package org.sushi.client.gui;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Die View-Klasse für den Vorraum (Login-Bereich).
 * Zeigt die Anmelde- und Registrierungsmöglichkeiten.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class VorraumView {

    /** Das Hauptfenster der Anwendung */
    private final Stage stage;

    /** Eingabefeld für den Benutzernamen */
    private TextField benutzernameFeld;

    /** Eingabefeld für das Passwort */
    private PasswordField passwortFeld;

    /** Button zum Anmelden */
    private Button anmeldenButton;

    /** Button zur Registrierung */
    private Button registrierenButton;

    /** Link für "Passwort vergessen" */
    private Hyperlink passwortVergessenLink;

    /** Label für Statusmeldungen */
    private Label statusLabel;

    /** Anzeige für das Logo */
    private ImageView logoView;

    /**
     * Konstruktor für die VorraumView.
     *
     * @param stage Das Hauptfenster der Anwendung
     */
    public VorraumView(Stage stage) {
        this.stage = stage;
        initUI();
    }

    /**
     * Initialisiert die komplette Benutzeroberfläche.
     */
    private void initUI() {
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
                "-fx-background-color: white;" +
                        "-fx-background-radius: 25;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 20, 0, 0, 10);"
        );
        cardBox.setMaxWidth(400);

        // Logo
        logoView = loadImage("/images/Icons/sushi.png", 70, 70);

        // Titel
        Label titel;
        if (logoView != null) {
            titel = new Label("Sushi Go!");
            titel.setFont(Font.font("Poppins", FontWeight.BOLD, 36));
            titel.setTextFill(Color.web("#4A4A4A"));
        } else {
            titel = new Label("🍣 Sushi Go!");
            titel.setFont(Font.font("Poppins", FontWeight.BOLD, 36));
            titel.setTextFill(Color.web("#4A4A4A"));
        }

        Label untertitel = new Label("Willkommen zurück!");
        untertitel.setFont(Font.font("Poppins", FontWeight.NORMAL, 16));
        untertitel.setTextFill(Color.web("#9B9B9B"));

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #FFE4B5;");
        separator.setMaxWidth(200);

        // Eingabefelder
        HBox benutzernameBox = createInputFieldWithImage("Benutzername", "/images/Icons/user.png");
        benutzernameFeld = (TextField) benutzernameBox.getChildren().get(1);

        HBox passwortBox = createPasswordFieldWithImage("Passwort", "/images/Icons/padlock.png");
        passwortFeld = (PasswordField) passwortBox.getChildren().get(1);

        // Buttons
        anmeldenButton = createAnmeldenButton();
        registrierenButton = createRegistrierenButton();

        // Link "Passwort vergessen?"
        passwortVergessenLink = new Hyperlink("Passwort vergessen?");
        passwortVergessenLink.setFont(Font.font("Open Sans", 11));
        passwortVergessenLink.setTextFill(Color.web("#9B9B9B"));
        passwortVergessenLink.setStyle(
                "-fx-underline: true;" +
                        "-fx-cursor: hand;"
        );
        passwortVergessenLink.setOnMouseEntered(e ->
                passwortVergessenLink.setTextFill(Color.web("#FF6B6B"))
        );
        passwortVergessenLink.setOnMouseExited(e ->
                passwortVergessenLink.setTextFill(Color.web("#9B9B9B"))
        );

        // Button-Box mit Passwort-Link darunter
        VBox buttonBox = new VBox(8);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(anmeldenButton, registrierenButton, passwortVergessenLink);

        statusLabel = new Label();
        statusLabel.setFont(Font.font("Open Sans", 12));
        statusLabel.setTextFill(Color.web("#E74C3C"));
        statusLabel.setVisible(false);

        // Zusammenbau
        VBox contentBox = new VBox(15);
        contentBox.setAlignment(Pos.CENTER);

        if (logoView != null) {
            contentBox.getChildren().addAll(logoView, titel, untertitel, separator,
                    benutzernameBox, passwortBox, buttonBox, statusLabel);
        } else {
            contentBox.getChildren().addAll(titel, untertitel, separator,
                    benutzernameBox, passwortBox, buttonBox, statusLabel);
        }

        cardBox.getChildren().add(contentBox);
        BorderPane.setAlignment(cardBox, Pos.CENTER);
        mainLayout.setCenter(cardBox);

        Scene scene = new Scene(mainLayout, 450, 620);
        stage.setTitle("Sushi Go! - Anmeldung");
        stage.setScene(scene);

        // Fenster kann vergrößert/verkleinert werden
        stage.setResizable(true);
        stage.setMinWidth(450);
        stage.setMinHeight(620);
    }

    /**
     * Lädt ein Bild aus den Ressourcen.
     *
     * @param path Der Pfad zum Bild
     * @param width Die gewünschte Breite
     * @param height Die gewünschte Höhe
     * @return ImageView oder null bei Fehler
     */
    private ImageView loadImage(String path, int width, int height) {
        try {
            var url = getClass().getResourceAsStream(path);
            if (url == null) {
                System.err.println("Bild nicht gefunden: " + path);
                return null;
            }
            Image image = new Image(url);
            ImageView imageView = new ImageView(image);
            imageView.setFitHeight(height);
            imageView.setFitWidth(width);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception e) {
            System.err.println("Fehler beim Laden von " + path + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Erstellt ein Textfeld mit einer Bild-Ikone.
     *
     * @param prompt Der Platzhalter-Text
     * @param iconPath Der Pfad zur Ikone
     * @return Die zusammengebaute HBox
     */
    private HBox createInputFieldWithImage(String prompt, String iconPath) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle(
                "-fx-background-color: #FFF8E7;" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #FFE4B5;" +
                        "-fx-border-radius: 15;" +
                        "-fx-padding: 0 0 0 15;"
        );
        box.setPrefWidth(280);

        ImageView icon = loadImage(iconPath, 18, 18);
        javafx.scene.Node iconNode;
        if (icon != null) {
            iconNode = icon;
        } else {
            Label fallback = new Label("👤");
            fallback.setFont(Font.font(16));
            iconNode = fallback;
        }

        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-family: 'Open Sans';" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 12 15 12 0;"
        );
        field.setPrefWidth(220);

        box.getChildren().addAll(iconNode, field);
        return box;
    }

    /**
     * Erstellt ein Passwortfeld mit einer Bild-Ikone.
     *
     * @param prompt Der Platzhalter-Text
     * @param iconPath Der Pfad zur Ikone
     * @return Die zusammengebaute HBox
     */
    private HBox createPasswordFieldWithImage(String prompt, String iconPath) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle(
                "-fx-background-color: #FFF8E7;" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: #FFE4B5;" +
                        "-fx-border-radius: 15;" +
                        "-fx-padding: 0 0 0 15;"
        );
        box.setPrefWidth(280);

        ImageView icon = loadImage(iconPath, 18, 18);
        javafx.scene.Node iconNode;
        if (icon != null) {
            iconNode = icon;
        } else {
            Label fallback = new Label("🔒");
            fallback.setFont(Font.font(16));
            iconNode = fallback;
        }

        PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-family: 'Open Sans';" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 12 15 12 0;"
        );
        field.setPrefWidth(220);

        box.getChildren().addAll(iconNode, field);
        return box;
    }

    /**
     * Erstellt den Anmelden-Button.
     *
     * @return Der konfigurierte Button
     */
    private Button createAnmeldenButton() {
        Button btn = new Button("Anmelden");
        btn.setStyle(
                "-fx-background-color: #FF6B6B;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 12 40 12 40;" +
                        "-fx-background-radius: 30;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(gaussian, rgba(255,107,107,0.3), 10, 0, 0, 3);"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: #FF5252; -fx-text-fill: white; -fx-font-family: 'Poppins'; " +
                        "-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 40 12 40; " +
                        "-fx-background-radius: 30; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: #FF6B6B; -fx-text-fill: white; -fx-font-family: 'Poppins'; " +
                        "-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 40 12 40; " +
                        "-fx-background-radius: 30; -fx-cursor: hand;"));
        return btn;
    }

    /**
     * Erstellt den Registrieren-Button.
     *
     * @return Der konfigurierte Button
     */
    private Button createRegistrierenButton() {
        Button btn = new Button("Registrieren");
        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #4ECDC4;" +
                        "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 8 20 8 20;" +
                        "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #3DBDB4; -fx-font-family: 'Poppins'; " +
                        "-fx-font-size: 14px; -fx-padding: 8 20 8 20; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #4ECDC4; -fx-font-family: 'Poppins'; " +
                        "-fx-font-size: 14px; -fx-padding: 8 20 8 20; -fx-cursor: hand;"));
        return btn;
    }

    /**
     * Erstellt das dekorative Hintergrundmuster.
     *
     * @return Das Pane mit den Hintergrundkreisen
     */
    private Pane createBackgroundPattern() {
        Pane pattern = new Pane();
        pattern.setStyle("-fx-background-color: transparent;");
        pattern.setPrefSize(450, 620);

        Circle circle1 = new Circle(50, 50, 80);
        circle1.setFill(Color.web("#FFE4B5"));
        circle1.setOpacity(0.3);

        Circle circle2 = new Circle(400, 560, 100);
        circle2.setFill(Color.web("#FF6B6B"));
        circle2.setOpacity(0.1);

        Circle circle3 = new Circle(380, 100, 40);
        circle3.setFill(Color.web("#4ECDC4"));
        circle3.setOpacity(0.2);

        pattern.getChildren().addAll(circle1, circle2, circle3);
        return pattern;
    }

    // ========== GETTER ==========

    public TextField getBenutzernameFeld() { return benutzernameFeld; }
    public PasswordField getPasswortFeld() { return passwortFeld; }
    public Button getAnmeldenButton() { return anmeldenButton; }
    public Button getRegistrierenButton() { return registrierenButton; }
    public Hyperlink getPasswortVergessenLink() { return passwortVergessenLink; }

    /**
     * Setzt die Statusnachricht.
     *
     * @param nachricht Die Nachricht
     * @param istFehler true für Fehler, false für Erfolg
     */
    public void setStatusNachricht(String nachricht, boolean istFehler) {
        statusLabel.setText(nachricht);
        statusLabel.setStyle(istFehler ?
                "-fx-text-fill: #E74C3C; -fx-font-family: 'Open Sans'; -fx-font-size: 12px;" :
                "-fx-text-fill: #2ECC71; -fx-font-family: 'Open Sans'; -fx-font-size: 12px;");
        statusLabel.setVisible(true);
    }

    /**
     * Zeigt das Fenster an.
     */
    public void show() { stage.show(); }

    /**
     * Schließt das Fenster.
     */
    public void close() { stage.close(); }

    /**
     * Leert die Eingabefelder.
     */
    public void clearFields() {
        benutzernameFeld.clear();
        passwortFeld.clear();
    }
}