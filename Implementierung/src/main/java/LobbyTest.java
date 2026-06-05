package org.sushi.client.test;

import javafx.application.Application;
import javafx.stage.Stage;
import org.sushi.client.controller.LobbyController;
import org.sushi.client.gui.LobbyView;
import org.sushi.client.network.ClientVerbindung;
import org.sushi.shared.dto.SpielerDTO;
import org.sushi.shared.enums.SpielerStatus;

/**
 * Testklasse für die Lobby-Ansicht.
 * Startet die Lobby ohne Server-Verbindung (mit Testdaten).
 *
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class LobbyTest extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Simuliere einen eingeloggten Spieler
        SpielerDTO testSpieler = new SpielerDTO("Michel", SpielerStatus.ONLINE);

        ClientVerbindung verbindung = new ClientVerbindung();

        LobbyController controller = new LobbyController(verbindung, testSpieler);
        LobbyView lobbyView = new LobbyView(primaryStage, testSpieler, controller);
    }
}