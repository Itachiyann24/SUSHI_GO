package org.sushi.client.gui;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Die Ansicht (View) für den Vorraum (Login/Registrierungs-Bildschirm).
 * 
 * Entspricht den Erwartungen mit "Sushi Go!" Titel, Benutzername/Passwort-Feldern
 * und den Buttons "Anmelden" und "Registrieren".
 * 
 * @author Pascal Nague
 * @version 1.0
 * @see VorraumController
 */

public class VorraumView {
    
    private final Stage stage;
    private TextField benutzernameFeld;
    private PasswordField passwortFeld;
    private Button anmeldenButton;
    private Button registrierenButton;
    private Label statusLabel;

    /**
     * Konstruktor für die VorraumView.
     * 
     * @param stage Die JavaFX-Bühne, auf der die Szene angezeigt wird
     */

    public VorraumView(Stage stage) {
        this.stage = stage;
        initUI();
    }

    /**
     * Initialisiert alle UI-Komponenten.
     * Entspricht Lastenheft /NF220 (Systemsprache Deutsch).
     */

    private void initUI() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-padding: 30; -fx-background-color: #f5f5f5;");

        // Titel mit optionalem Logo
        Label titel = new Label("Sushi Go!");
        titel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Eventuell ein kleines Logo  aus resources/images/Icons/sushi.png
        ImageView logo = null;
        try {
            Image image = new Image(getClass().getResourceAsStream("/images/Icons/sushi.png"));
            logo = new ImageView(image);
            logo.setFitHeight(80);
            logo.setFitWidth(80);
        } catch (Exception e) {
            // Logo nicht vorhanden, einfach ignorieren
        }

        benutzernameFeld = new TextField();
        benutzernameFeld.setPromptText("Benutzername");
        benutzernameFeld.setStyle("-fx-pref-width: 250px; -fx-padding: 10px;");

        passwortFeld = new PasswordField();
        passwortFeld.setPromptText("Passwort");
        passwortFeld.setStyle("-fx-pref-width: 250px; -fx-padding: 10px;");

        anmeldenButton = new Button("Anmelden");
        anmeldenButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 10px 20px;");
        
        registrierenButton = new Button("Registrieren");
        registrierenButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10px 20px;");

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");

        VBox buttonBox = new VBox(10, anmeldenButton, registrierenButton);
        buttonBox.setAlignment(Pos.CENTER);

        if (logo != null) {
            root.getChildren().addAll(logo, titel, benutzernameFeld, passwortFeld, buttonBox, statusLabel);
        } else {
            root.getChildren().addAll(titel, benutzernameFeld, passwortFeld, buttonBox, statusLabel);
        }

        Scene scene = new Scene(root, 350, 450);
        stage.setTitle("Sushi Go! - Anmeldung");
        stage.setScene(scene);
        stage.setResizable(false);
    }

    // Getter für den Controller
    public TextField getBenutzernameFeld() { return benutzernameFeld; }
    public PasswordField getPasswortFeld() { return passwortFeld; }
    public Button getAnmeldenButton() { return anmeldenButton; }
    public Button getRegistrierenButton() { return registrierenButton; }
    
    /**
     * Setzt eine Statusnachricht für den Benutzer.
     * 
     * @param nachricht Die anzuzeigende Nachricht
     * @param istFehler true für Fehler (rot), false für Erfolg (grün)
     */
    public void setStatusNachricht(String nachricht, boolean istFehler) {
        statusLabel.setText(nachricht);
        statusLabel.setStyle(istFehler ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
    }
    
    /**
     * Zeigt die View an.
     */

    public void show() {
        stage.show();
    }
    
    /**
     * Schließt die View.
     */

    public void close() {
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