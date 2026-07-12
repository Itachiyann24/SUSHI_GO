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

public class SpielRaumView {

    private final Stage stage;
    private final ClientVerbindung verbindung;
    private final ClientSession session;
    private final SpielerDTO spieler;
    private final String raumName;
    private final ChatClientService chatClientService;
    private final ClientEventBus eventBus;
    private SpielRaumController controller;

    public SpielRaumView(Stage stage, ClientVerbindung verbindung,
                         ClientSession session, SpielerDTO spieler,
                         String raumName, ChatClientService chatClientService,
                         ClientEventBus eventBus) {
        System.out.println("🔥🔥🔥 [SpielRaumView] CONSTRUCTEUR APPELE !!! 🔥🔥🔥");
        this.stage = stage;
        this.verbindung = verbindung;
        this.session = session;
        this.spieler = spieler;
        this.raumName = raumName;
        this.chatClientService = chatClientService;
        this.eventBus = eventBus;
    }

    public Scene createScene() {
        System.out.println("🔥🔥🔥 [SpielRaumView] createScene() A ETE APPELE !!! 🔥🔥🔥");
        System.out.println("   📌 raumName: " + raumName);
        System.out.println("   📌 spieler: " + spieler.benutzername());

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/sushi/gui/spielraum.fxml")
            );
            Parent root = loader.load();
            controller = loader.getController();

            System.out.println("🔍 [SpielRaumView] controller = " + (controller != null ? "non null" : "NULL"));

            controller.init(verbindung, session, spieler, raumName,
                    chatClientService, eventBus);

            Scene scene = new Scene(root, 700, 600);

            try {
                scene.getStylesheets().add(
                        getClass().getResource("/org/sushi/gui/stylespielraum.css").toExternalForm()
                );
            } catch (Exception e) {
                System.err.println("⚠️ CSS non trouvé");
            }

            return scene;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors du chargement de SpielRaumView", e);
        }
    }

    public void show() {
        System.out.println("🔥🔥🔥 [SpielRaumView] show() A ETE APPELE !!! 🔥🔥🔥");
        Scene scene = createScene();
        stage.setScene(scene);
        stage.setTitle("Sushi Go! - " + raumName);
        stage.setMinWidth(600);
        stage.setMinHeight(500);
        stage.show();
    }

    public void close() {
        System.out.println("🚪 [SpielRaumView] close()");
        if (controller != null) {
            controller.stop();
        }
        stage.close();
    }

    public Stage getStage() {
        return stage;
    }

    public SpielRaumController getController() {
        return controller;
    }
}