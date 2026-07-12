package org.sushi.client;

import org.sushi.client.controller.VorraumController;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.sushi.server.service.LobbyService;

/**
 * Hauptklasse fuer den Sushi Go!-Client.
 * <p>
 * Diese Klasse ist der Einstiegspunkt fuer die Client-Anwendung.
 * Sie initialisiert die Verbindung zum Server, erstellt die
 * Benutzeroberflaeche und startet die Anwendung.
 * </p>
 * <p>
 * Die Anwendung verwendet JavaFX fuer die GUI und kommuniziert
 * ueber HTTP mit dem Server.
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 1.0
 * @see VorraumView
 * @see VorraumController
 * @see ClientVerbindung
 */
public class ClientMain extends Application {

    private ClientVerbindung verbindung;
    private VorraumView view;
    private LobbyService lobbyService;

    /**
     * Hauptmethode zum Starten der Client-Anwendung.
     * <p>
     * Setzt die JavaFX-Plattform-Eigenschaft und startet die
     * JavaFX-Anwendung.
     * </p>
     *
     * @param args Kommandozeilenargumente (werden nicht verwendet)
     */
    public static void main(String[] args) {
        System.setProperty("javafx.platform", "desktop");
        launch(args);
    }

    /**
     * Startet die JavaFX-Anwendung.
     * <p>
     * Initialisiert die Verbindung zum Server, den Event-Bus,
     * die View und den Controller. Zeigt anschliessend die
     * Login-Ansicht an.
     * </p>
     *
     * @param primaryStage Die primaere Stage der Anwendung
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            verbindung = new ClientVerbindung();
            ClientEventBus eventBus = new ClientEventBus();
            view = new VorraumView(primaryStage);
            VorraumController controller = new VorraumController(view, verbindung, lobbyService, eventBus);

            view.show();

            primaryStage.toFront();
            primaryStage.requestFocus();

            System.out.println("View erfolgreich geoeffnet");

        } catch (Exception e) {
            System.err.println("Fehler beim Start: " + e.getMessage());
            e.printStackTrace();
            // Platform.exit();
        }
    }

    /**
     * Wird aufgerufen, wenn die Anwendung beendet wird.
     * <p>
     * Schliesst die View und fuehrt Aufraeumarbeiten durch.
     * </p>
     */
    @Override
    public void stop() {
        System.out.println("Sushi Go! Client wird beendet...");
        if (view != null) {
            view.close();
        }
        // Platform.exit();
    }
}