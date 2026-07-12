package org.sushi.client.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Map;

/**
 * View fuer die Spielende-Anzeige.
 * <p>
 * Diese Klasse stellt die grafische Benutzeroberflaeche dar, die nach
 * Beendigung eines Spiels angezeigt wird. Sie zeigt den Gewinner und
 * die Punktestaende aller Spieler an.
 * </p>
 * <p>
 * Die View enthaelt:
 * <ul>
 *   <li>Einen Titel "SPIEL BEENDET"</li>
 *   <li>Den Namen des Gewinners</li>
 *   <li>Die Punktestaende aller Spieler</li>
 *   <li>Einen Button zur Rueckkehr zur Lobby</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielEndeController
 * @see org.sushi.client.controller.SpielController
 */
public class SpielEndeView {

    private final Stage stage;
    private final String gewinner;
    private final Map<String, Integer> punktestaende;

    /**
     * Konstruktor fuer die SpielEndeView.
     *
     * @param stage Das Hauptfenster der Anwendung
     * @param gewinner Der Name des Gewinners
     * @param punktestaende Die Punktestaende aller Spieler (Map mit Name und Punkten)
     */
    public SpielEndeView(Stage stage, String gewinner, Map<String, Integer> punktestaende) {
        this.stage = stage;
        this.gewinner = gewinner;
        this.punktestaende = punktestaende;
        initUI();
    }

    /**
     * Initialisiert die Benutzeroberflaeche.
     * <p>
     * Erstellt das Hauptlayout mit der zentralen Anzeige fuer den Gewinner,
     * die Punktestaende und den Button zur Lobby.
     * </p>
     */
    private void initUI() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #FFF8E7;");

        VBox centerBox = new VBox(20);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(40));

        // Titel
        Label titel = new Label("SPIEL BEENDET");
        titel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #FF6B6B;");

        // Gewinner
        Label gewinnerLabel = new Label("Gewinner: " + gewinner);
        gewinnerLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2ECC71;");

        // Punktestaende
        VBox punkteBox = new VBox(8);
        punkteBox.setAlignment(Pos.CENTER);
        Label punkteTitel = new Label("Punktestaende");
        punkteTitel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #4A4A4A;");
        punkteBox.getChildren().add(punkteTitel);

        for (Map.Entry<String, Integer> entry : punktestaende.entrySet()) {
            Label punkteLabel = new Label(entry.getKey() + ": " + entry.getValue() + " Punkte");
            punkteLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #4A4A4A;");
            punkteBox.getChildren().add(punkteLabel);
        }

        // Button zur Lobby
        Button zurLobbyBtn = new Button("Zur Lobby");
        zurLobbyBtn.setStyle("-fx-background-color: #4ECDC4; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12 30; -fx-background-radius: 25; -fx-cursor: hand;");
        zurLobbyBtn.setOnAction(e -> {
            stage.close();
            // TODO: Lobby oeffnen
        });

        centerBox.getChildren().addAll(titel, gewinnerLabel, punkteBox, zurLobbyBtn);
        root.setCenter(centerBox);

        Scene scene = new Scene(root, 500, 500);
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - Spielende");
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
}