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
import org.sushi.client.audio.MusicPlayer;
import org.sushi.client.audio.SoundManager;

/**
 * View-Klasse fuer den Vorraum (Login-Bereich).
 * <p>
 * Diese Klasse stellt die grafische Benutzeroberflaeche fuer den Login-Bereich
 * der Anwendung dar. Sie enthaelt:
 * <ul>
 *   <li>Logo und Titel der Anwendung</li>
 *   <li>Eingabefelder fuer Benutzername und Passwort</li>
 *   <li>Button zum Anmelden</li>
 *   <li>Button zur Registrierung</li>
 *   <li>Link fuer "Passwort vergessen"</li>
 *   <li>Status-Label fuer Feedback</li>
 *   <li>Audio-Steuerung</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see org.sushi.client.controller.VorraumController
 * @see MusicPlayer
 * @see SoundManager
 */
public class VorraumView {

    private final Stage stage;
    private TextField benutzernameFeld;
    private PasswordField passwortFeld;
    private Button anmeldenButton;
    private Button registrierenButton;
    private Hyperlink passwortVergessenLink;
    private Label statusLabel;
    private ImageView logoView;
    private Button audioButton;
    private BorderPane mainLayout;

    /**
     * Konstruktor fuer die VorraumView.
     *
     * @param stage Das Hauptfenster der Anwendung
     */
    public VorraumView(Stage stage) {
        this.stage = stage;
        initUI();
        // Musik starten
        MusicPlayer.getInstance().play(MusicPlayer.MusicType.LOBBY);
        addAudioControl();
    }

    /**
     * Initialisiert die Benutzeroberflaeche.
     * <p>
     * Erstellt das Hauptlayout mit Hintergrundmuster, der zentralen Karte,
     * allen Eingabefeldern, Buttons und dem Status-Label.
     * </p>
     */
    private void initUI() {
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #FFF8E7;");

        Pane backgroundPattern = createBackgroundPattern();
        mainLayout.getChildren().add(backgroundPattern);

        VBox cardBox = new VBox(20);
        cardBox.setAlignment(Pos.CENTER);
        cardBox.setPadding(new javafx.geometry.Insets(45, 55, 55, 55));
        cardBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 25;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 20, 0, 0, 10);"
        );
        cardBox.setMaxWidth(400);

        logoView = loadImage("/images/Icons/sushi.png", 70, 70);

        Label titel;
        if (logoView != null) {
            titel = new Label("Sushi Go!");
            titel.setFont(Font.font("Poppins", FontWeight.BOLD, 36));
            titel.setTextFill(Color.web("#4A4A4A"));
        } else {
            titel = new Label("Sushi Go!");
            titel.setFont(Font.font("Poppins", FontWeight.BOLD, 36));
            titel.setTextFill(Color.web("#4A4A4A"));
        }

        Label untertitel = new Label("Willkommen zurueck!");
        untertitel.setFont(Font.font("Poppins", FontWeight.NORMAL, 16));
        untertitel.setTextFill(Color.web("#9B9B9B"));

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #FFE4B5;");
        separator.setMaxWidth(200);

        HBox benutzernameBox = createInputFieldWithImage("Benutzername", "/images/Icons/user.png");
        benutzernameFeld = (TextField) benutzernameBox.getChildren().get(1);

        HBox passwortBox = createPasswordFieldWithImage("Passwort", "/images/Icons/padlock.png");
        passwortFeld = (PasswordField) passwortBox.getChildren().get(1);

        anmeldenButton = createAnmeldenButton();
        registrierenButton = createRegistrierenButton();

        passwortVergessenLink = new Hyperlink("Passwort vergessen?");
        passwortVergessenLink.setFont(Font.font("Open Sans", 11));
        passwortVergessenLink.setTextFill(Color.web("#9B9B9B"));
        passwortVergessenLink.setStyle("-fx-underline: true; -fx-cursor: hand;");
        passwortVergessenLink.setOnMouseEntered(e ->
                passwortVergessenLink.setTextFill(Color.web("#FF6B6B"))
        );
        passwortVergessenLink.setOnMouseExited(e ->
                passwortVergessenLink.setTextFill(Color.web("#9B9B9B"))
        );

        VBox buttonBox = new VBox(8);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(anmeldenButton, registrierenButton, passwortVergessenLink);

        statusLabel = new Label();
        statusLabel.setFont(Font.font("Open Sans", 12));
        statusLabel.setTextFill(Color.web("#E74C3C"));
        statusLabel.setVisible(false);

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
        stage.setResizable(true);
        stage.setMinWidth(450);
        stage.setMinHeight(620);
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
    }

    /**
     * Laedt ein Bild aus den Ressourcen.
     *
     * @param path Der Pfad zum Bild
     * @param width Die gewuenschte Breite
     * @param height Die gewuenschte Hoehe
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
            Label fallback = new Label("Benutzer");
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
            Label fallback = new Label("Passwort");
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

    /**
     * Gibt das Benutzername-Eingabefeld zurueck.
     *
     * @return Das TextField fuer den Benutzernamen
     */
    public TextField getBenutzernameFeld() { return benutzernameFeld; }

    /**
     * Gibt das Passwort-Eingabefeld zurueck.
     *
     * @return Das PasswordField fuer das Passwort
     */
    public PasswordField getPasswortFeld() { return passwortFeld; }

    /**
     * Gibt den Anmelden-Button zurueck.
     *
     * @return Der Button zum Anmelden
     */
    public Button getAnmeldenButton() { return anmeldenButton; }

    /**
     * Gibt den Registrieren-Button zurueck.
     *
     * @return Der Button zur Registrierung
     */
    public Button getRegistrierenButton() { return registrierenButton; }

    /**
     * Gibt den "Passwort vergessen"-Link zurueck.
     *
     * @return Der Hyperlink fuer "Passwort vergessen"
     */
    public Hyperlink getPasswortVergessenLink() { return passwortVergessenLink; }

    // ========== OEFFENTLICHE METHODEN ==========

    /**
     * Setzt die Statusnachricht.
     *
     * @param nachricht Die Nachricht
     * @param istFehler true fuer Fehler, false fuer Erfolg
     */
    public void setStatusNachricht(String nachricht, boolean istFehler) {
        statusLabel.setText(nachricht);
        statusLabel.setStyle(istFehler ?
                "-fx-text-fill: #E74C3C; -fx-font-family: 'Open Sans'; -fx-font-size: 12px;" :
                "-fx-text-fill: #2ECC71; -fx-font-family: 'Open Sans'; -fx-font-size: 12px;");
        statusLabel.setVisible(true);
    }

    /**
     * Zeigt die View an.
     */
    public void show() { stage.show(); }

    /**
     * Schliesst die View und stoppt die Musik.
     */
    public void close() {
        MusicPlayer.getInstance().stop();
        stage.close();
    }

    /**
     * Leert die Eingabefelder.
     */
    public void clearFields() {
        benutzernameFeld.clear();
        passwortFeld.clear();
    }
}