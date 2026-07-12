package org.sushi.client.gui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.sushi.client.controller.SpielRaumController;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.client.service.ChatClientService;
import org.sushi.client.session.ClientSession;
import org.sushi.shared.dto.SpielerDTO;

import java.io.IOException;

/**
 * View fuer den Spielraum (SpielRaum).
 * <p>
 * Diese Klasse ist verantwortlich fuer die Darstellung der grafischen
 * Benutzeroberflaeche des Spielraums. Sie laedt die FXML-Datei,
 * initialisiert den Controller und stellt die Verbindung zwischen
 * der UI und der Geschaeftslogik her.
 * </p>
 * <p>
 * Die View enthaelt:
 * <ul>
 *   <li>Chat-Funktionalitaet</li>
 *   <li>Kartenanzeige und -auswahl</li>
 *   <li>Timer-Anzeige</li>
 *   <li>Gegneranzeige</li>
 *   <li>Spielstatus-Anzeige</li>
 * </ul>
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see SpielRaumController
 * @see ChatClientService
 * @see ClientEventBus
 */
public class SpielRaumView {

    private final Stage stage;
    private final ClientVerbindung verbindung;
    private final ClientSession session;
    private final SpielerDTO spieler;
    private final String raumName;
    private final ChatClientService chatClientService;
    private final ClientEventBus eventBus;
    private SpielRaumController controller;

    /**
     * Konstruktor fuer die SpielRaumView.
     *
     * @param stage Das Hauptfenster der Anwendung
     * @param verbindung Die HTTP-Verbindung zum Server
     * @param session Die ClientSession
     * @param spieler Der aktuell eingeloggte Spieler
     * @param raumName Der Name des Spielraums
     * @param chatClientService Der Chat-Service fuer die Kommunikation
     * @param eventBus Der Event-Bus fuer die Ereigniskommunikation
     */
    public SpielRaumView(Stage stage, ClientVerbindung verbindung,
                         ClientSession session, SpielerDTO spieler,
                         String raumName, ChatClientService chatClientService,
                         ClientEventBus eventBus) {
        System.out.println("[SpielRaumView] KONSTRUKTOR AUFGERUFEN!");
        this.stage = stage;
        this.verbindung = verbindung;
        this.session = session;
        this.spieler = spieler;
        this.raumName = raumName;
        this.chatClientService = chatClientService;
        this.eventBus = eventBus;
    }

    /**
     * Erstellt die Szene fuer den Spielraum.
     * <p>
     * Laedt die FXML-Datei, initialisiert den Controller und
     * erstellt die Szene mit den Stylesheets.
     * </p>
     *
     * @return Die erstellte Scene
     * @throws RuntimeException Wenn die FXML-Datei nicht geladen werden kann
     */
    public Scene createScene() {
        System.out.println("[SpielRaumView] createScene() AUFGERUFEN!");
        System.out.println("   raumName: " + raumName);
        System.out.println("   spieler: " + spieler.benutzername());

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/sushi/gui/spielraum.fxml")
            );
            Parent root = loader.load();
            controller = loader.getController();

            System.out.println("[SpielRaumView] controller = " + (controller != null ? "nicht null" : "NULL"));

            controller.init(verbindung, session, spieler, raumName,
                    chatClientService, eventBus);

            Scene scene = new Scene(root, 700, 600);

            try {
                scene.getStylesheets().add(
                        getClass().getResource("/org/sushi/gui/stylespielraum.css").toExternalForm()
                );
            } catch (Exception e) {
                System.err.println("CSS nicht gefunden");
            }

            return scene;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Fehler beim Laden von SpielRaumView", e);
        }
    }

    /**
     * Zeigt die View an.
     * <p>
     * Erstellt die Szene, setzt sie auf die Stage und zeigt das Fenster an.
     * </p>
     */
    public void show() {
        System.out.println("[SpielRaumView] show() AUFGERUFEN!");
        Scene scene = createScene();
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - " + raumName);
        stage.setMinWidth(600);
        stage.setMinHeight(500);
        stage.show();
    }

    /**
     * Schliesst die View und stoppt den Controller.
     */
    public void close() {
        System.out.println("[SpielRaumView] close()");
        if (controller != null) {
            controller.stop();
        }
        stage.close();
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
     * Gibt den Controller zurueck.
     *
     * @return Der SpielRaumController
     */
    public SpielRaumController getController() {
        return controller;
    }
}