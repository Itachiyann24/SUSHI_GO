package org.sushi.client;

import javafx.application.Application;
import javafx.stage.Stage;
import org.sushi.client.controller.VorraumController;
import org.sushi.client.gui.VorraumView;
import org.sushi.client.network.ClientVerbindung;

public class ClientMain extends Application {
    
    private ClientVerbindung verbindung;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        verbindung = new ClientVerbindung();
        
        VorraumView view = new VorraumView(primaryStage);
        VorraumController controller = new VorraumController(view, verbindung);
        
        view.show();
    }
    
    @Override
    public void stop() {
        System.out.println("Sushi Go! wird beendet...");
    }
}