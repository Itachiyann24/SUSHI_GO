package org.sushi.client;

import org.sushi.client.controller.VorraumController;
import org.sushi.client.event.ClientEventBus;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.sushi.server.service.LobbyService;

public class ClientMain extends Application {

    private ClientVerbindung verbindung;
    private VorraumView view;
    private LobbyService lobbyService;

    public static void main(String[] args) {
        // Force l'initialisation de JavaFX
        System.setProperty("javafx.platform", "desktop");
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            verbindung = new ClientVerbindung();
            ClientEventBus eventBus = new ClientEventBus();
            view = new VorraumView(primaryStage);
            VorraumController controller = new VorraumController(view, verbindung, lobbyService, eventBus);

            // Afficher la fenêtre
            view.show();

            // Mettre la fenêtre au premier plan
            primaryStage.toFront();
            primaryStage.requestFocus();

            System.out.println("Fenêtre affichée avec succès!");

        } catch (Exception e) {
            System.err.println("Fehler beim Start: " + e.getMessage());
            e.printStackTrace();
            //Platform.exit();
        }
    }

    @Override
    public void stop() {
        System.out.println("Sushi Go! Client wird beendet...");
        if (view != null) {
            view.close();
        }
       // Platform.exit();
    }
}
