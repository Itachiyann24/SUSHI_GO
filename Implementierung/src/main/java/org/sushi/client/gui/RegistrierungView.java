package org.sushi.client.gui;

import javafx.geometry.Insets;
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
import org.sushi.client.controller.RegistrierungController;

import java.util.Random;

/**
 * Die View-Klasse für die Registrierung eines neuen Spielers.
 * Der Avatar wird automatisch zugewiesen.
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class RegistrierungView {

    /** Das Hauptfenster der Anwendung */
    private final Stage stage;

    /** Der Controller für die Registrierungs-Logik */
    private final RegistrierungController controller;

    /** Eingabefeld für den Benutzernamen */
    private TextField benutzernameFeld;

    /** Eingabefeld für das Passwort */
    private PasswordField passwortFeld;

    /** Eingabefeld für die Passwort-Wiederholung */
    private PasswordField passwortWiederholenFeld;

    /** Eingabefeld für den Vornamen */
    private TextField vorNameFeld;

    /** Eingabefeld für den Nachnamen */
    private TextField nachNameFeld;

    /** Eingabefeld für die E-Mail */
    private TextField emailFeld;

    /** Label für Statusmeldungen */
    private Label statusLabel;

    /** Button zum Registrieren */
    private Button registrierenButton;

    /** Anzeige für den Avatar */
    private ImageView avatarImageView;

    /** Liste der verfügbaren Avatare */
    private static final String[] AVATAR_PATHS = {
            "/images/Avatars/a1.png",
            "/images/Avatars/a2.png",
            "/images/Avatars/a3.png",
            "/images/Avatars/a4.png",
            "/images/Avatars/a5.png",
            "/images/Avatars/a6.png",
            "/images/Avatars/a7.png",
            "/images/Avatars/a8.png"
    };

    /** Pfad zum ausgewählten Avatar */
    private String selectedAvatarPath;

    /**
     * Konstruktor für die RegistrierungView.
     *
     * @param stage Das Hauptfenster der Anwendung
     * @param controller Der zugehörige Controller
     */
    public RegistrierungView(Stage stage, RegistrierungController controller) {
        this.stage = stage;
        this.controller = controller;
        this.controller.setView(this);
        // Avatar zufällig auswählen
        this.selectedAvatarPath = getRandomAvatar();
        initUI();
    }

    /**
     * Wählt zufällig einen Avatar aus.
     *
     * @return Der Pfad zum ausgewählten Avatar
     */
    private String getRandomAvatar() {
        Random random = new Random();
        return AVATAR_PATHS[random.nextInt(AVATAR_PATHS.length)];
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
        VBox cardBox = new VBox(15);
        cardBox.setAlignment(Pos.CENTER);
        cardBox.setPadding(new Insets(45, 55, 55, 55));
        cardBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 25;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 20, 0, 0, 10);"
        );
        cardBox.setMaxWidth(450);

        // Titel
        Label titel = new Label("Registrierung");
        titel.setFont(Font.font("Poppins", FontWeight.BOLD, 28));
        titel.setTextFill(Color.web("#4A4A4A"));

        Label untertitel = new Label("Erstelle dein Sushi Go! Konto");
        untertitel.setFont(Font.font("Poppins", FontWeight.NORMAL, 14));
        untertitel.setTextFill(Color.web("#9B9B9B"));

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #FFE4B5;");
        separator.setMaxWidth(200);

        // Avatar-Auswahl
        VBox avatarBox = createAvatarSelection();

        // Eingabefelder
        HBox benutzernameBox = createInputFieldWithImage("Benutzername", "/images/Icons/user.png");
        benutzernameFeld = (TextField) benutzernameBox.getChildren().get(1);

        HBox passwortBox = createPasswordFieldWithImage("Passwort", "/images/Icons/padlock.png");
        passwortFeld = (PasswordField) passwortBox.getChildren().get(1);

        HBox passwortWiederholenBox = createPasswordFieldWithImage("Passwort wiederholen", "/images/Icons/padlock.png");
        passwortWiederholenFeld = (PasswordField) passwortWiederholenBox.getChildren().get(1);

        HBox vorNameBox = createInputFieldWithImage("Vorname", "/images/Icons/user.png");
        vorNameFeld = (TextField) vorNameBox.getChildren().get(1);

        HBox nachNameBox = createInputFieldWithImage("Nachname", "/images/Icons/user.png");
        nachNameFeld = (TextField) nachNameBox.getChildren().get(1);

        HBox emailBox = createInputFieldWithImage("E-Mail", "/images/Icons/email.png");
        emailFeld = (TextField) emailBox.getChildren().get(1);

        // Status Label
        statusLabel = new Label();
        statusLabel.setFont(Font.font("Open Sans", 12));
        statusLabel.setVisible(false);

        // Buttons
        registrierenButton = createRegistrierenButton();
        Button zurueckButton = createZurueckButton();

        // Hinweis zum Avatar
        Label avatarHint = new Label("🔄 Avatar wird automatisch zugewiesen");
        avatarHint.setFont(Font.font("Open Sans", 10));
        avatarHint.setTextFill(Color.web("#9B9B9B"));

        VBox buttonBox = new VBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(registrierenButton, zurueckButton, avatarHint);

        // Zusammenbau
        VBox contentBox = new VBox(12);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.getChildren().addAll(
                titel, untertitel, separator,
                avatarBox,
                benutzernameBox, passwortBox, passwortWiederholenBox,
                vorNameBox, nachNameBox, emailBox,
                statusLabel, buttonBox
        );

        cardBox.getChildren().add(contentBox);
        BorderPane.setAlignment(cardBox, Pos.CENTER);
        mainLayout.setCenter(cardBox);

        Scene scene = new Scene(mainLayout, 500, 800);
        stage.setTitle("Sushi Go! - Registrierung");
        stage.setScene(scene);

        // Fenster kann vergrößert/verkleinert werden
        stage.setResizable(true);
        stage.setMinWidth(500);
        stage.setMinHeight(750);
    }

    /**
     * Erstellt die Avatar-Auswahl mit automatischer Zuweisung.
     *
     * @return Die zusammengebaute VBox
     */
    private VBox createAvatarSelection() {
        VBox avatarContainer = new VBox(8);
        avatarContainer.setAlignment(Pos.CENTER);
        avatarContainer.setStyle("-fx-padding: 5; -fx-background-color: #FFF8E7; -fx-background-radius: 15;");

        Label avatarLabel = new Label("Dein Avatar");
        avatarLabel.setFont(Font.font("Poppins", FontWeight.BOLD, 14));
        avatarLabel.setTextFill(Color.web("#4A4A4A"));

        // Avatar anzeigen
        avatarImageView = new ImageView();
        avatarImageView.setFitHeight(80);
        avatarImageView.setFitWidth(80);
        avatarImageView.setPreserveRatio(true);

        // Avatar laden
        loadAvatar(selectedAvatarPath);

        // Button zum Wechseln des Avatars
        Button changeAvatarBtn = new Button("🔄 Avatar wechseln");
        changeAvatarBtn.setStyle(
                "-fx-background-color: #4ECDC4;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 6 15;" +
                        "-fx-background-radius: 20;" +
                        "-fx-cursor: hand;"
        );
        changeAvatarBtn.setOnAction(e -> {
            selectedAvatarPath = getRandomAvatar();
            loadAvatar(selectedAvatarPath);
        });

        avatarContainer.getChildren().addAll(avatarLabel, avatarImageView, changeAvatarBtn);
        return avatarContainer;
    }

    /**
     * Lädt den Avatar.
     *
     * @param path Der Pfad zum Avatar-Bild
     */
    private void loadAvatar(String path) {
        try {
            var url = getClass().getResourceAsStream(path);
            if (url != null) {
                Image image = new Image(url);
                avatarImageView.setImage(image);
            } else {
                // Fallback: Emoji
                avatarImageView.setImage(null);
                avatarImageView.setStyle("-fx-font-size: 40px;");
                avatarImageView.setFitWidth(60);
                avatarImageView.setFitHeight(60);
            }
        } catch (Exception e) {
            System.err.println("Fehler beim Laden des Avatars: " + e.getMessage());
        }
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
     * Erstellt den Registrieren-Button.
     *
     * @return Der konfigurierte Button
     */
    private Button createRegistrierenButton() {
        Button btn = new Button("Registrieren");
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
        btn.setOnAction(e -> controller.registrieren());
        return btn;
    }

    /**
     * Erstellt den Zurück-Button.
     *
     * @return Der konfigurierte Button
     */
    private Button createZurueckButton() {
        Button btn = new Button("← Zurück zum Login");
        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #4ECDC4;" +
                        "-fx-font-family: 'Poppins';" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 8 20 8 20;" +
                        "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #3DBDB4; -fx-font-family: 'Poppins'; " +
                        "-fx-font-size: 13px; -fx-padding: 8 20 8 20; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: #4ECDC4; -fx-font-family: 'Poppins'; " +
                        "-fx-font-size: 13px; -fx-padding: 8 20 8 20; -fx-cursor: hand;"));
        btn.setOnAction(e -> controller.zurueck());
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
        pattern.setPrefSize(500, 800);

        Circle circle1 = new Circle(50, 50, 80);
        circle1.setFill(Color.web("#FFE4B5"));
        circle1.setOpacity(0.3);

        Circle circle2 = new Circle(450, 750, 100);
        circle2.setFill(Color.web("#FF6B6B"));
        circle2.setOpacity(0.1);

        Circle circle3 = new Circle(430, 100, 40);
        circle3.setFill(Color.web("#4ECDC4"));
        circle3.setOpacity(0.2);

        pattern.getChildren().addAll(circle1, circle2, circle3);
        return pattern;
    }

    // ========== GETTER ==========

    public TextField getBenutzernameFeld() { return benutzernameFeld; }
    public PasswordField getPasswortFeld() { return passwortFeld; }
    public PasswordField getPasswortWiederholenFeld() { return passwortWiederholenFeld; }
    public TextField getVorNameFeld() { return vorNameFeld; }
    public TextField getNachNameFeld() { return nachNameFeld; }
    public TextField getEmailFeld() { return emailFeld; }
    public Label getStatusLabel() { return statusLabel; }
    public Button getRegistrierenButton() { return registrierenButton; }
    public String getSelectedAvatarPath() { return selectedAvatarPath; }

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
     * Gibt das Hauptfenster zurück.
     *
     * @return Das Stage-Objekt
     */
    public Stage getStage() { return stage; }
}